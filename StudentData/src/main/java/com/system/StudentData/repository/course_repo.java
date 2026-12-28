
package com.system.StudentData.repository;

import com.system.StudentData.model.Courses;
import com.system.StudentData.model.course_term;
import com.system.StudentData.model.campus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface course_repo extends JpaRepository<Courses, Long> {

    @Query("""
            SELECT c FROM Courses c
            WHERE c.course_term = :courseTerm
            AND c.course_campus = :courseCampus
            AND (
                LOWER(c.course_code) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(c.course_name) LIKE LOWER(CONCAT('%', :search, '%'))
            )
            ORDER BY c.course_code
            """)
    List<Courses> searchCoursesForSuggestions(
            @Param("courseTerm") course_term courseTerm,
            @Param("courseCampus") campus courseCampus,
            @Param("search") String search
    );


    @Query("""
            SELECT c FROM Courses c
            WHERE UPPER(c.course_code) = UPPER(:courseCode)
            AND c.course_term = :courseTerm
            AND c.course_campus = :courseCampus
            """)
    Optional<Courses> findCourseOffering(
            @Param("courseCode") String courseCode,
            @Param("courseTerm") course_term courseTerm,
            @Param("courseCampus") campus courseCampus
    );


    // Retrieve every existing offering of a particular course code.
    @Query("""
            SELECT c FROM Courses c
            WHERE UPPER(c.course_code) = UPPER(:courseCode)
            ORDER BY c.course_term, c.course_campus
            """)
    List<Courses> findOfferingsByCode(
            @Param("courseCode") String courseCode
    );
}
