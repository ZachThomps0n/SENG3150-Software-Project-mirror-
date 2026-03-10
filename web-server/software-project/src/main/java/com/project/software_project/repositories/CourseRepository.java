package com.project.software_project.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.project.software_project.entities.Course;

public interface CourseRepository extends JpaRepository<Course, Long> {
    
}
