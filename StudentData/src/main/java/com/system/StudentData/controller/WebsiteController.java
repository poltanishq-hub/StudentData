
package com.system.StudentData.controller;

import com.system.StudentData.model.Courses;
import com.system.StudentData.model.Enrollment;
import com.system.StudentData.model.Student;
import com.system.StudentData.model.course_term;
import com.system.StudentData.repository.course_repo;
import com.system.StudentData.repository.enrollment_repo;
import com.system.StudentData.repository.student_repo;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Controller
public class WebsiteController {

    @Autowired
    private course_repo course_repo;

    @Autowired
    private student_repo student_repo;

    @Autowired
    private enrollment_repo enrollmentRepository;


    @GetMapping("/login")
    public String login(Model model) {
        return "login";
    }


    public Student findByUsernameAndPassword(String username, String password) {

        Student student_by_username =
                student_repo.findById(username).orElse(null);

        if (student_by_username != null
                && student_by_username.getPassword().equals(password)) {
            return student_by_username;
        }

        return null;
    }


    @PostMapping("/login")
    public String loginUser(
            @RequestParam("username") String username,
            @RequestParam("password") String password,
            HttpServletRequest request,
            Model model) {

        Student student =
                student_repo.findByUsernameAndPassword(username, password);

        if (student == null) {
            model.addAttribute("error", "Invalid username or password");
            return "login";
        }

        HttpSession oldSession = request.getSession(false);

        if (oldSession != null) {
            oldSession.invalidate();
        }

        HttpSession newSession = request.getSession(true);
        newSession.setAttribute("loggedInUsername", student.getUsername());

        return "redirect:/dashboard";
    }


    @GetMapping("/register")
    public String register(Model model) {
        return "register";
    }


    @PostMapping("/register")
    public String registerStudent(
            @RequestParam("name") String name,
            @RequestParam("student_id") String student_id,
            @RequestParam("username") String username,
            @RequestParam("password") String password,
            @RequestParam("email") String email,
            @RequestParam("phone_number") String phone_number,
            Model model) {

        Student student = new Student(
                name,
                student_id,
                username,
                password,
                email,
                phone_number
        );

        if (student_repo.existsById(username)) {
            model.addAttribute("error", "Student already exists");
            return "register";
        }

        student_repo.save(student);

        return "redirect:/login";
    }


    @GetMapping("/dashboard")
    public String dashboard(
            HttpSession session,
            Model model) {

        String loggedInUsername =
                (String) session.getAttribute("loggedInUsername");

        if (loggedInUsername == null) {
            return "redirect:/login";
        }

        Student student =
                student_repo.findById(loggedInUsername).orElse(null);

        if (student == null) {
            session.invalidate();
            return "redirect:/login";
        }

        model.addAttribute("student", student);


        // Retrieve pending course IDs from the session.
        @SuppressWarnings("unchecked")
        List<Long> pendingCourseIds =
                (List<Long>) session.getAttribute("pendingCourses");

        List<Courses> pendingCourseDetails = new ArrayList<>();

        if (pendingCourseIds != null) {
            for (Long courseId : pendingCourseIds) {
                course_repo.findById(courseId)
                        .ifPresent(pendingCourseDetails::add);
            }
        }

        model.addAttribute("pendingCourses", pendingCourseDetails);


        // Retrieve permanently saved courses from the database.
        List<Enrollment> currentEnrollments =
                enrollmentRepository.findByStudent_Username(loggedInUsername);

        List<Courses> currentCourses = currentEnrollments.stream()
                .map(Enrollment::getCourse)
                .collect(Collectors.toList());

        model.addAttribute("currentCourses", currentCourses);


        // Separate saved courses by academic term.
        List<Courses> fallCourses = currentCourses.stream()
                .filter(course -> course.getCourse_term() == course_term.FALL)
                .collect(Collectors.toList());

        List<Courses> winterCourses = currentCourses.stream()
                .filter(course -> course.getCourse_term() == course_term.WINTER)
                .collect(Collectors.toList());

        List<Courses> yearLongCourses = currentCourses.stream()
                .filter(course -> course.getCourse_term() == course_term.YEAR_LONG)
                .collect(Collectors.toList());

        List<Courses> summerCourses = currentCourses.stream()
                .filter(course -> course.getCourse_term() == course_term.SUMMER)
                .collect(Collectors.toList());

        model.addAttribute("fallCourses", fallCourses);
        model.addAttribute("winterCourses", winterCourses);
        model.addAttribute("yearLongCourses", yearLongCourses);
        model.addAttribute("summerCourses", summerCourses);

        model.addAttribute("totalCourses", currentCourses.size());

        return "dashboard";
    }


    @PostMapping("/logout")
    public String logOut(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }


    @PostMapping("/update-profile")
    public String updateProfile(
            @RequestParam("email") String email,
            @RequestParam("phone_number") String phoneNumber,
            HttpSession session) {

        String username =
                (String) session.getAttribute("loggedInUsername");

        if (username == null) {
            return "redirect:/login";
        }

        Student student =
                student_repo.findById(username).orElse(null);

        if (student == null) {
            session.invalidate();
            return "redirect:/login";
        }

        student.setEmail(email.trim());
        student.setPhoneNumber(phoneNumber.trim());

        student_repo.save(student);

        return "redirect:/dashboard";
    }
}
