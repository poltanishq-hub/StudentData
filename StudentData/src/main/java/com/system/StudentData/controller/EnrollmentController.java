package com.system.StudentData.controller;

import com.system.StudentData.model.*;
import com.system.StudentData.repository.course_repo;
import com.system.StudentData.repository.enrollment_repo;
import com.system.StudentData.repository.student_repo;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.*;

@Controller
public class EnrollmentController {

    @Autowired
    private enrollment_repo enrollmentRepository;

    @Autowired
    private course_repo courseRepository;

    @Autowired
    private student_repo studentRepository;


    // Return course suggestions for the autocomplete.
    @GetMapping("/course-suggestions")
    @ResponseBody
    public List<Map<String, String>> courseSuggestions(
            HttpSession session,
            @RequestParam String courseTerm,
            @RequestParam String courseCampus,
            @RequestParam String search) {

        String username = (String) session.getAttribute("loggedInUsername");

        if (username == null) {
            return Collections.emptyList();
        }

        if (search == null || search.trim().length() < 2) {
            return Collections.emptyList();
        }

        try {
            course_term term = course_term.valueOf(courseTerm);
            campus selectedCampus = campus.valueOf(courseCampus);

            List<Courses> courses =
                    courseRepository.searchCoursesForSuggestions(
                            term,
                            selectedCampus,
                            search.trim()
                    );

            List<Map<String, String>> suggestions = new ArrayList<>();

            for (Courses course : courses) {
                Map<String, String> suggestion = new HashMap<>();

                suggestion.put("courseCode", course.getCourse_code());
                suggestion.put("courseName", course.getCourse_name());
                suggestion.put("courseTerm", course.getCourse_term().name());
                suggestion.put("courseCampus", course.getCourse_campus().name());

                suggestions.add(suggestion);
            }

            return suggestions;

        } catch (IllegalArgumentException exception) {
            return Collections.emptyList();
        }
    }


    // Add a selected course to the pending session list.
    @PostMapping("/add-course")
    public String addCourse(
            HttpSession session,
            @RequestParam String courseTerm,
            @RequestParam String courseCampus,
            @RequestParam String courseCode,
            RedirectAttributes redirectAttributes) {

        String username = (String) session.getAttribute("loggedInUsername");

        if (username == null) {
            return "redirect:/login";
        }

        String code = courseCode.trim().toUpperCase();

        course_term term;
        campus selectedCampus;

        try {
            term = course_term.valueOf(courseTerm);
            selectedCampus = campus.valueOf(courseCampus);
        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute(
                    "error", "Invalid academic term or campus."
            );
            return "redirect:/dashboard";
        }

        // Find the exact course offering selected by the student.
        Courses course = courseRepository.findCourseOffering(
                code,
                term,
                selectedCampus
        ).orElse(null);

        if (course == null) {
            redirectAttributes.addFlashAttribute(
                    "error", "Please select a valid course from the suggestions."
            );
            return "redirect:/dashboard";
        }

        List<Long> pendingCourseIds = getPendingCourses(session);

        Long courseId = course.getCourseId();

        if (pendingCourseIds.contains(courseId)) {
            redirectAttributes.addFlashAttribute(
                    "error", "This course is already in your pending list."
            );
            return "redirect:/dashboard";
        }

        // Prevent adding a course offering that is already saved.
        List<Enrollment> existingEnrollments =
                enrollmentRepository.findByStudent_Username(username);

        for (Enrollment enrollment : existingEnrollments) {
            if (enrollment.getCourse().getCourseId().equals(courseId)) {
                redirectAttributes.addFlashAttribute(
                        "error", "You are already enrolled in this course."
                );
                return "redirect:/dashboard";
            }
        }

        pendingCourseIds.add(courseId);
        session.setAttribute("pendingCourses", pendingCourseIds);

        redirectAttributes.addFlashAttribute(
                "success", "Course added to your pending list."
        );

        return "redirect:/dashboard";
    }


    // Remove a course from the pending session list.
    @PostMapping("/remove-course")
    public String removeCourse(
            HttpSession session,
            @RequestParam Long courseId,
            RedirectAttributes redirectAttributes) {

        String username = (String) session.getAttribute("loggedInUsername");

        if (username == null) {
            return "redirect:/login";
        }

        List<Long> pendingCourseIds = getPendingCourses(session);

        if (pendingCourseIds.remove(courseId)) {
            session.setAttribute("pendingCourses", pendingCourseIds);

            redirectAttributes.addFlashAttribute(
                    "success", "Course removed from your pending list."
            );
        } else {
            redirectAttributes.addFlashAttribute(
                    "error", "That course was not in your pending list."
            );
        }

        return "redirect:/dashboard";
    }


    // Permanently save all pending courses.
    @PostMapping("/save-courses")
    @Transactional
    public String saveCourses(
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        String username = (String) session.getAttribute("loggedInUsername");

        if (username == null) {
            return "redirect:/login";
        }

        List<Long> pendingCourseIds = getPendingCourses(session);

        if (pendingCourseIds.isEmpty()) {
            redirectAttributes.addFlashAttribute(
                    "error", "You do not have any pending courses to save."
            );
            return "redirect:/dashboard";
        }

        Student student = studentRepository.findById(username).orElse(null);

        if (student == null) {
            session.invalidate();
            return "redirect:/login";
        }

        List<Enrollment> existingEnrollments =
                enrollmentRepository.findByStudent_Username(username);

        Set<Long> existingCourseIds = new HashSet<>();

        for (Enrollment enrollment : existingEnrollments) {
            existingCourseIds.add(
                    enrollment.getCourse().getCourseId()
            );
        }

        List<Enrollment> enrollmentsToSave = new ArrayList<>();

        // Validate every pending course before saving anything.
        for (Long courseId : pendingCourseIds) {

            Courses course = courseRepository.findById(courseId).orElse(null);

            if (course == null) {
                redirectAttributes.addFlashAttribute(
                        "error",
                        "A course in your pending list could not be found. "
                                + "Your pending list has been kept."
                );
                return "redirect:/dashboard";
            }

            if (existingCourseIds.contains(courseId)) {
                continue;
            }

            enrollmentsToSave.add(new Enrollment(student, course));
            existingCourseIds.add(courseId);
        }

        enrollmentRepository.saveAll(enrollmentsToSave);

        // Clear the pending list only after saving succeeds.
        session.removeAttribute("pendingCourses");

        redirectAttributes.addFlashAttribute(
                "success",
                enrollmentsToSave.isEmpty()
                        ? "You were already enrolled in all selected courses."
                        : "Your courses have been saved successfully."
        );

        return "redirect:/dashboard";
    }


    // Retrieve pending course IDs from the session.
    @SuppressWarnings("unchecked")
    private List<Long> getPendingCourses(HttpSession session) {

        List<Long> pendingCourseIds =
                (List<Long>) session.getAttribute("pendingCourses");

        if (pendingCourseIds == null) {
            pendingCourseIds = new ArrayList<>();
            session.setAttribute("pendingCourses", pendingCourseIds);
        }

        return pendingCourseIds;
    }
}