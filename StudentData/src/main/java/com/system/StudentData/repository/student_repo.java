package com.system.StudentData.repository;

import com.system.StudentData.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface student_repo extends JpaRepository<Student, String> {

    public Student findByUsernameAndPassword(String username, String password);
}
