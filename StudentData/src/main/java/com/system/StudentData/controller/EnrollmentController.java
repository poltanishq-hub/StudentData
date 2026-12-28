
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


    // -----------------------------------------------------
    // ADD COURSES: AUTOCOMPLETE
    // -----------------------------------------------------

    @GetMapping("/course-suggestions")
    @ResponseBody
    public List<Map<String, String>> courseSuggestions(
            HttpSession session,
            @RequestParam String courseTerm,
            @RequestParam String courseCampus,
            @RequestParam String search) {

        String username = (String) session.getAttribute("loggedInUsername");

        if (username == null || search == null || search.trim().length() < 2) {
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


    // -----------------------------------------------------
    // ADD COURSES: QUEUE
    // -----------------------------------------------------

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

        String code = courseCode.trim().toUpperCase();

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
                    "error", "This course is already pending."
            );
            return "redirect:/dashboard";
        }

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


    // -----------------------------------------------------
    // ADD COURSES: REMOVE FROM PENDING ADDITIONS
    // -----------------------------------------------------

    @PostMapping("/remove-course")
    public String removeCourse(
            HttpSession session,
            @RequestParam Long courseId,
            RedirectAttributes redirectAttributes) {

        if (session.getAttribute("loggedInUsername") == null) {
            return "redirect:/login";
        }

        List<Long> pendingCourseIds = getPendingCourses(session);

        if (pendingCourseIds.remove(courseId)) {
            session.setAttribute("pendingCourses", pendingCourseIds);

            redirectAttributes.addFlashAttribute(
                    "success", "Course removed from your pending additions."
            );
        } else {
            redirectAttributes.addFlashAttribute(
                    "error", "That course was not in your pending additions."
            );
        }

        return "redirect:/dashboard";
    }


    // -----------------------------------------------------
    // ADD COURSES: SAVE
    // -----------------------------------------------------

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
                    "error", "There are no pending course additions."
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
            existingCourseIds.add(enrollment.getCourse().getCourseId());
        }

        List<Enrollment> enrollmentsToSave = new ArrayList<>();

        for (Long courseId : pendingCourseIds) {
            Courses course = courseRepository.findById(courseId).orElse(null);

            if (course == null) {
                redirectAttributes.addFlashAttribute(
                        "error",
                        "A pending course could not be found. No courses were saved."
                );
                return "redirect:/dashboard";
            }

            if (!existingCourseIds.contains(courseId)) {
                enrollmentsToSave.add(new Enrollment(student, course));
                existingCourseIds.add(courseId);
            }
        }

        enrollmentRepository.saveAll(enrollmentsToSave);
        session.removeAttribute("pendingCourses");

        redirectAttributes.addFlashAttribute(
                "success",
                enrollmentsToSave.isEmpty()
                        ? "You were already enrolled in all selected courses."
                        : "Your courses have been saved successfully."
        );

        return "redirect:/dashboard";
    }


    // -----------------------------------------------------
    // REMOVE COURSES: LOAD ENROLLED COURSES FOR A TERM
    // -----------------------------------------------------

    @GetMapping("/enrolled-course-options")
    @ResponseBody
    public List<Map<String, String>> enrolledCourseOptions(
            HttpSession session,
            @RequestParam String courseTerm) {

        String username = (String) session.getAttribute("loggedInUsername");

        if (username == null) {
            return Collections.emptyList();
        }

        course_term selectedTerm;

        try {
            selectedTerm = course_term.valueOf(courseTerm);
        } catch (IllegalArgumentException exception) {
            return Collections.emptyList();
        }

        List<Enrollment> enrollments =
                enrollmentRepository.findByStudent_Username(username);

        List<Long> pendingRemovalIds = getPendingCourseRemovals(session);

        List<Map<String, String>> options = new ArrayList<>();

        for (Enrollment enrollment : enrollments) {

            Courses course = enrollment.getCourse();

            if (course.getCourse_term() != selectedTerm) {
                continue;
            }

            // Do not show a course that is already pending removal.
            if (pendingRemovalIds.contains(enrollment.getEnrollmentId())) {
                continue;
            }

            Map<String, String> option = new HashMap<>();

            option.put(
                    "enrollmentId",
                    enrollment.getEnrollmentId().toString()
            );
            option.put("courseCode", course.getCourse_code());
            option.put("courseName", course.getCourse_name());
            option.put("courseCampus", course.getCourse_campus().name());

            options.add(option);
        }

        return options;
    }


    // -----------------------------------------------------
    // REMOVE COURSES: QUEUE A REMOVAL
    // -----------------------------------------------------

    @PostMapping("/queue-course-removal")
    public String queueCourseRemoval(
            HttpSession session,
            @RequestParam Long enrollmentId,
            RedirectAttributes redirectAttributes) {

        String username = (String) session.getAttribute("loggedInUsername");

        if (username == null) {
            return "redirect:/login";
        }

        Enrollment enrollment =
                enrollmentRepository.findById(enrollmentId).orElse(null);

        // Verify that the selected enrollment belongs to this student.
        if (enrollment == null
                || !username.equals(enrollment.getStudent().getUsername())) {

            redirectAttributes.addFlashAttribute(
                    "error", "The selected enrollment could not be found."
            );
            return "redirect:/dashboard";
        }

        List<Long> pendingRemovalIds = getPendingCourseRemovals(session);

        if (pendingRemovalIds.contains(enrollmentId)) {
            redirectAttributes.addFlashAttribute(
                    "error", "This course is already pending removal."
            );
            return "redirect:/dashboard";
        }

        pendingRemovalIds.add(enrollmentId);
        session.setAttribute("pendingCourseRemovals", pendingRemovalIds);

        redirectAttributes.addFlashAttribute(
                "success", "Course added to pending removals."
        );

        return "redirect:/dashboard";
    }


    // -----------------------------------------------------
    // REMOVE COURSES: UNDO A PENDING REMOVAL
    // -----------------------------------------------------

    @PostMapping("/cancel-course-removal")
    public String cancelCourseRemoval(
            HttpSession session,
            @RequestParam Long enrollmentId,
            RedirectAttributes redirectAttributes) {

        String username = (String) session.getAttribute("loggedInUsername");

        if (username == null) {
            return "redirect:/login";
        }

        Enrollment enrollment =
                enrollmentRepository.findById(enrollmentId).orElse(null);

        if (enrollment == null
                || !username.equals(enrollment.getStudent().getUsername())) {

            redirectAttributes.addFlashAttribute(
                    "error", "The selected enrollment could not be verified."
            );
            return "redirect:/dashboard";
        }

        List<Long> pendingRemovalIds = getPendingCourseRemovals(session);

        if (pendingRemovalIds.remove(enrollmentId)) {
            session.setAttribute("pendingCourseRemovals", pendingRemovalIds);

            redirectAttributes.addFlashAttribute(
                    "success", "Course removal cancelled."
            );
        } else {
            redirectAttributes.addFlashAttribute(
                    "error", "This course was not pending removal."
            );
        }

        return "redirect:/dashboard";
    }


    // -----------------------------------------------------
    // REMOVE COURSES: CONFIRM AND DELETE
    // -----------------------------------------------------

    @PostMapping("/save-course-removals")
    @Transactional
    public String saveCourseRemovals(
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        String username = (String) session.getAttribute("loggedInUsername");

        if (username == null) {
            return "redirect:/login";
        }

        List<Long> pendingRemovalIds = getPendingCourseRemovals(session);

        if (pendingRemovalIds.isEmpty()) {
            redirectAttributes.addFlashAttribute(
                    "error", "There are no pending course removals to confirm."
            );
            return "redirect:/dashboard";
        }

        List<Enrollment> enrollmentsToDelete = new ArrayList<>();

        // Verify every enrollment before deleting any of them.
        for (Long enrollmentId : pendingRemovalIds) {

            Enrollment enrollment =
                    enrollmentRepository.findById(enrollmentId).orElse(null);

            if (enrollment == null
                    || !username.equals(enrollment.getStudent().getUsername())) {

                redirectAttributes.addFlashAttribute(
                        "error",
                        "A pending enrollment could not be verified. "
                                + "No courses were removed."
                );
                return "redirect:/dashboard";
            }

            enrollmentsToDelete.add(enrollment);
        }

        enrollmentRepository.deleteAll(enrollmentsToDelete);

        session.removeAttribute("pendingCourseRemovals");

        redirectAttributes.addFlashAttribute(
                "success", "Your selected course removals have been confirmed."
        );

        return "redirect:/dashboard";
    }


    // -----------------------------------------------------
    // SESSION HELPERS
    // -----------------------------------------------------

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


    @SuppressWarnings("unchecked")
    private List<Long> getPendingCourseRemovals(HttpSession session) {

        List<Long> pendingRemovalIds =
                (List<Long>) session.getAttribute("pendingCourseRemovals");

        if (pendingRemovalIds == null) {
            pendingRemovalIds = new ArrayList<>();
            session.setAttribute("pendingCourseRemovals", pendingRemovalIds);
        }

        return pendingRemovalIds;
    }
}
