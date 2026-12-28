
package com.system.StudentData.controller;

import com.system.StudentData.model.Courses;
import com.system.StudentData.model.Enrollment;
import com.system.StudentData.model.campus;
import com.system.StudentData.model.course_term;
import com.system.StudentData.repository.course_repo;
import com.system.StudentData.repository.enrollment_repo;

import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.*;

@Controller
public class UpdateCourseController {

    @Autowired
    private enrollment_repo enrollmentRepository;

    @Autowired
    private course_repo courseRepository;


    // -----------------------------------------------------
    // LOAD ENROLLED COURSES FOR THE SELECTED TERM
    // -----------------------------------------------------

    @GetMapping("/update-course-options")
    @ResponseBody
    public List<Map<String, String>> updateCourseOptions(
            HttpSession session,
            @RequestParam String courseTerm) {

        String username =
                (String) session.getAttribute("loggedInUsername");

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

        List<Long> pendingRemovalIds =
                getPendingCourseRemovals(session);

        List<Map<String, String>> options = new ArrayList<>();

        for (Enrollment enrollment : enrollments) {

            Courses course = enrollment.getCourse();

            if (course.getCourse_term() != selectedTerm) {
                continue;
            }

            if (pendingRemovalIds.contains(
                    enrollment.getEnrollmentId())) {
                continue;
            }

            Map<String, String> option = new LinkedHashMap<>();

            option.put(
                    "enrollmentId",
                    enrollment.getEnrollmentId().toString()
            );

            option.put("courseCode", course.getCourse_code());
            option.put("courseName", course.getCourse_name());

            options.add(option);
        }

        return options;
    }


    // -----------------------------------------------------
    // FIND THE SELECTED ENROLLMENT AND AVAILABLE OFFERINGS
    // -----------------------------------------------------

    @GetMapping("/find-course-for-update")
    @ResponseBody
    public Map<String, Object> findCourseForUpdate(
            HttpSession session,
            @RequestParam Long enrollmentId) {

        String username =
                (String) session.getAttribute("loggedInUsername");

        if (username == null) {
            return errorResponse("Your session has expired.");
        }

        Enrollment enrollment =
                enrollmentRepository.findById(enrollmentId)
                        .orElse(null);

        if (enrollment == null
                || !username.equals(
                enrollment.getStudent().getUsername())) {

            return errorResponse(
                    "The selected enrollment could not be found."
            );
        }

        if (getPendingCourseRemovals(session)
                .contains(enrollmentId)) {

            return errorResponse(
                    "A course pending removal cannot be updated."
            );
        }

        Courses currentCourse = enrollment.getCourse();

        // Only retrieve offerings with the same course code.
        List<Courses> offerings =
                courseRepository.findOfferingsByCode(
                        currentCourse.getCourse_code()
                );

        List<Map<String, String>> availableOfferings =
                new ArrayList<>();

        Set<String> availableTerms = new LinkedHashSet<>();
        Set<String> availableCampuses = new LinkedHashSet<>();

        for (Courses offering : offerings) {

            Map<String, String> option = new LinkedHashMap<>();

            option.put(
                    "courseTerm",
                    offering.getCourse_term().name()
            );

            option.put(
                    "courseTermLabel",
                    getTermLabel(offering.getCourse_term())
            );

            option.put(
                    "courseCampus",
                    offering.getCourse_campus().name()
            );

            option.put(
                    "courseCampusLabel",
                    getCampusLabel(offering.getCourse_campus())
            );

            availableOfferings.add(option);

            availableTerms.add(
                    offering.getCourse_term().name()
            );

            availableCampuses.add(
                    offering.getCourse_campus().name()
            );
        }

        Map<String, Object> response = new LinkedHashMap<>();

        response.put("success", true);

        response.put(
                "enrollmentId",
                enrollment.getEnrollmentId()
        );

        response.put(
                "courseCode",
                currentCourse.getCourse_code()
        );

        response.put(
                "courseName",
                currentCourse.getCourse_name()
        );

        response.put(
                "currentTerm",
                currentCourse.getCourse_term().name()
        );

        response.put(
                "currentTermLabel",
                getTermLabel(currentCourse.getCourse_term())
        );

        response.put(
                "currentCampus",
                currentCourse.getCourse_campus().name()
        );

        response.put(
                "currentCampusLabel",
                getCampusLabel(currentCourse.getCourse_campus())
        );

        response.put("availableTerms", availableTerms);
        response.put("availableCampuses", availableCampuses);
        response.put("availableOfferings", availableOfferings);

        return response;
    }


    // -----------------------------------------------------
    // UPDATE THE EXISTING ENROLLMENT
    // -----------------------------------------------------

    @PostMapping("/update-course")
    @Transactional
    public String updateCourse(
            HttpSession session,
            @RequestParam Long enrollmentId,
            @RequestParam String courseTerm,
            @RequestParam String courseCampus,
            RedirectAttributes redirectAttributes) {

        String username =
                (String) session.getAttribute("loggedInUsername");

        if (username == null) {
            return "redirect:/login";
        }

        // Retrieve the existing enrollment.
        Enrollment enrollment =
                enrollmentRepository.findById(enrollmentId)
                        .orElse(null);

        // Verify ownership.
        if (enrollment == null
                || !username.equals(
                enrollment.getStudent().getUsername())) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "The selected enrollment could not be found."
            );

            return "redirect:/dashboard#updateCourses";
        }

        if (getPendingCourseRemovals(session)
                .contains(enrollmentId)) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "A course pending removal cannot be updated."
            );

            return "redirect:/dashboard#updateCourses";
        }

        course_term selectedTerm;
        campus selectedCampus;

        try {

            selectedTerm = course_term.valueOf(courseTerm);
            selectedCampus = campus.valueOf(courseCampus);

        } catch (IllegalArgumentException exception) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "Invalid academic term or campus."
            );

            return "redirect:/dashboard#updateCourses";
        }

        Courses currentCourse = enrollment.getCourse();

        // Find the existing catalog entry for the selected
        // term and campus, using the ORIGINAL course code.
        Courses updatedCourse =
                courseRepository.findCourseOffering(
                        currentCourse.getCourse_code(),
                        selectedTerm,
                        selectedCampus
                ).orElse(null);

        if (updatedCourse == null) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "This course is not offered for the selected term and campus."
            );

            return "redirect:/dashboard#updateCourses";
        }

        // Prevent duplicate enrollment in the target offering.
        List<Enrollment> existingEnrollments =
                enrollmentRepository.findByStudent_Username(username);

        for (Enrollment existing : existingEnrollments) {

            if (existing.getEnrollmentId().equals(enrollmentId)) {
                continue;
            }

            if (existing.getCourse().getCourseId()
                    .equals(updatedCourse.getCourseId())) {

                redirectAttributes.addFlashAttribute(
                        "error",
                        "You are already enrolled in that course offering."
                );

                return "redirect:/dashboard#updateCourses";
            }
        }

        // No change is needed if the enrollment already points
        // to the requested course offering.
        if (currentCourse.getCourseId()
                .equals(updatedCourse.getCourseId())) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "You have not changed the course information."
            );

            return "redirect:/dashboard#updateCourses";
        }

        // IMPORTANT:
        // Update the existing enrollment's foreign key.
        // Do not modify the Courses entity or courses table.
        enrollment.setCourse(updatedCourse);

        enrollmentRepository.save(enrollment);

        redirectAttributes.addFlashAttribute(
                "success",
                "Your course enrollment has been updated successfully."
        );

        return "redirect:/dashboard#updateCourses";
    }


    // -----------------------------------------------------
    // DISPLAY LABEL HELPERS
    // -----------------------------------------------------

    private String getTermLabel(course_term term) {

        switch (term) {

            case FALL:
                return "Fall";

            case WINTER:
                return "Winter";

            case SUMMER:
                return "Summer";

            case YEAR_LONG:
                return "Year-long";

            default:
                return term.name();
        }
    }


    private String getCampusLabel(campus selectedCampus) {

        switch (selectedCampus) {

            case ST_GEORGE:
                return "St. George";

            case MISSISSAUGA:
                return "Mississauga";

            case SCARBOROUGH:
                return "Scarborough";

            default:
                return selectedCampus.name();
        }
    }


    // -----------------------------------------------------
    // RESPONSE AND SESSION HELPERS
    // -----------------------------------------------------

    private Map<String, Object> errorResponse(String message) {

        Map<String, Object> response = new LinkedHashMap<>();

        response.put("success", false);
        response.put("message", message);

        return response;
    }


    @SuppressWarnings("unchecked")
    private List<Long> getPendingCourseRemovals(
            HttpSession session) {

        List<Long> pendingRemovalIds =
                (List<Long>) session.getAttribute(
                        "pendingCourseRemovals"
                );

        if (pendingRemovalIds == null) {
            return Collections.emptyList();
        }

        return pendingRemovalIds;
    }
}
