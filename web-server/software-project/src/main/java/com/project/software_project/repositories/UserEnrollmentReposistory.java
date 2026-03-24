package com.project.software_project.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.project.software_project.entities.UserEnrollment;

public interface UserEnrollmentReposistory extends JpaRepository<UserEnrollment, Long> {
    @Query("SELECT u FROM UserEnrollment u WHERE u.course.course_id = :courseId")
    List<UserEnrollment> findAllByCourseId(@Param("courseId") Long courseId);

    @Query("SELECT u FROM UserEnrollment u WHERE u.user.userId = :userId")
    List<UserEnrollment> findAllByUserId(@Param("userId") Long userId);



}
