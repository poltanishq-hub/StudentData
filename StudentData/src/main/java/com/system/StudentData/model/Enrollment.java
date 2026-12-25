//package com.system.StudentData.model;
//
//import jakarta.persistence.*;
//
//enum course_term{
//    FALL,
//    WINTER,
//    YEAR_LONG
//}
//
//@Entity
//public class Enrollment {
//
//    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    private Long enrollment_id;
//
//    @Column(nullable=false)
//    @ManyToOne
//    @JoinColumn(name="student_username")
//    private String student_username;
//
//    @Column(nullable=false)
//    @ManyToOne
//    @JoinColumn(name="course_code")
//    private String course_code;
//
//    @Enumerated(EnumType.STRING)
//    @Column(nullable=false)
//    private course_term course_term;
//
//    public Long getEnrollment_id() {
//        return enrollment_id;
//    }
//
//    public void setEnrollment_id(Long enrollment_id) {
//        this.enrollment_id = enrollment_id;
//    }
//
//    public String getStudent_username() {
//        return student_username;
//    }
//
//    public void setStudent_username(String student_username) {
//        this.student_username = student_username;
//    }
//
//    public String getCourse_code() {
//        return course_code;
//    }
//
//    public void setCourse_code(String course_code) {
//        this.course_code = course_code;
//    }
//
//    public course_term getCourse_term() {
//        return course_term;
//    }
//
//    public void setCourse_term(course_term course_term) {
//        this.course_term = course_term;
//    }
//}
