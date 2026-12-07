package com.system.StudentData.repository;

import com.system.StudentData.model.Courses;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface course_repo extends JpaRepository<Courses, String>{
}
