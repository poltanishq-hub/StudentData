package com.system.StudentData.model;

import jakarta.persistence.*;

@Entity
@Table(
        name = "courses",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_course_offering",
                        columnNames = {
                                "course_code",
                                "course_term",
                                "course_campus"
                        }
                )
        }
)
public class Courses {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "course_id")
    private Long courseId;

    @Column(name = "course_code", nullable = false)
    private String course_code;

    @Column(name = "course_name", nullable = false)
    private String course_name;

    @Enumerated(EnumType.STRING)
    @Column(name = "course_term", nullable = false)
    private course_term course_term;

    @Column(name = "course_department", nullable = false)
    private String course_department;

    @Enumerated(EnumType.STRING)
    @Column(name = "course_campus", nullable = false)
    private campus course_campus;

    public Courses() {
    }

    public Long getCourseId() {
        return courseId;
    }

    public void setCourseId(Long courseId) {
        this.courseId = courseId;
    }

    public String getCourse_code() {
        return course_code;
    }

    public void setCourse_code(String course_code) {
        this.course_code = course_code;
    }

    public String getCourse_name() {
        return course_name;
    }

    public void setCourse_name(String course_name) {
        this.course_name = course_name;
    }

    public course_term getCourse_term() {
        return course_term;
    }

    public void setCourse_term(course_term course_term) {
        this.course_term = course_term;
    }

    public String getCourse_department() {
        return course_department;
    }

    public void setCourse_department(String course_department) {
        this.course_department = course_department;
    }

    public campus getCourse_campus() {
        return course_campus;
    }

    public void setCourse_campus(campus course_campus) {
        this.course_campus = course_campus;
    }
}