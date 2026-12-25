package com.system.StudentData.controller;


import com.system.StudentData.model.Student;
import com.system.StudentData.repository.course_repo;
import com.system.StudentData.repository.student_repo;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;



@Controller
public class WebsiteController {

    @GetMapping("/login")
    public String login(Model model) {
        return "login";
    }

    @Autowired
    private course_repo course_repo;
    @Autowired
    private student_repo student_repo;

    public Student findByUsernameAndPassword(String username, String password) {
        Student student_by_username = student_repo.findById(username).orElse(null);
        if(student_by_username != null && student_by_username.getPassword().equals(password)) {
            return student_by_username;
        }
        return null;
    }

    @PostMapping("/login")
    public String loginUser(
            @RequestParam("username") String username,
            @RequestParam("password") String password,
            HttpServletRequest request,
            Model model){

        Student student = student_repo.findByUsernameAndPassword(username, password);
        if(student == null){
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

        Student student = new Student(name, student_id, username, password, email, phone_number);

        if(student_repo.existsById(username)){
            model.addAttribute("error", "Student already exists");
            return "register";
        }
        student_repo.save(student);
        return "redirect:/login";
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session,
                            Model model) {

        String loggedInUsername = (String) session.getAttribute("loggedInUsername");
        if(loggedInUsername == null){
            return "redirect:/login";
        }

        Student student = student_repo.findById(loggedInUsername).orElse(null);
        if(student == null){
            session.invalidate();
            return "redirect:/login";
        }
        model.addAttribute("student", student);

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

        // Get the currently logged-in username
        String username = (String) session.getAttribute("loggedInUsername");

        // Make sure the user is logged in
        if (username == null) {
            return "redirect:/login";
        }

        // Retrieve the existing student
        Student student = student_repo.findById(username).orElse(null);

        if (student == null) {
            session.invalidate();
            return "redirect:/login";
        }

        // Update the existing student object
        student.setEmail(email.trim());
        student.setPhoneNumber(phoneNumber.trim());

        // Save the updated student to the database
        student_repo.save(student);

        // Reload the dashboard
        return "redirect:/dashboard";
    }

}
