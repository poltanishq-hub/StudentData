package com.system.StudentData.repository;

import com.system.StudentData.model.Enrollment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface enrollment_repo extends JpaRepository<Enrollment, Long> {

    List<Enrollment> findByStudent_Username(String username);
}