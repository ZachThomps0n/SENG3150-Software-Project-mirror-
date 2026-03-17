package com.project.software_project.dtos;

import java.util.List;

import com.project.software_project.entities.Course;

import lombok.Data;


public class DashconfigDto {
    
    @Data 
    public static class DashconfigRequest {
        private Long userId;
    }

    @Data 
    public static class DashconfigResponse {
       List<Course> courseList;
    }

}
