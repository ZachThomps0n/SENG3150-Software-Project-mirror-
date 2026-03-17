package com.project.software_project.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.project.software_project.entities.CourseContent;

public interface CourseContentRepository extends JpaRepository<CourseContent, Long> {
    
    @Query("SELECT c FROM CourseContent c WHERE c.course.course_id = :courseId")
    List<CourseContent> findAllContentById(@Param("courseId") Long course_id);

    @Query("SELECT c FROM CourseContent c WHERE c.s3Key = :s3Key")
    CourseContent findByS3Key(@Param("s3Key") String s3Key);

}
