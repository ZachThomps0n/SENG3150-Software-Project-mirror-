package com.project.software_project.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.project.software_project.compositeKeys.UserCourseId;
import com.project.software_project.entities.Course;
import com.project.software_project.entities.UserCourses;

public interface UserCoursesRepository extends JpaRepository<UserCourses, UserCourseId> {
    @Query("SELECT c FROM UserCourses c LEFT JOIN FETCH c.course WHERE c.user.user_id = :userId AND c.currently_enrolled = TRUE")
    List<UserCourses> findUsersCurrentCourses(@Param("userId") Long user_id);
}
