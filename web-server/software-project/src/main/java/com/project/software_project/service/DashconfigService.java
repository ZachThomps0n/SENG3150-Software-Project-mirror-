package com.project.software_project.service;

import java.util.List;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.stereotype.Service;

import com.project.software_project.dtos.DashconfigDto;
import com.project.software_project.repositories.UserEnrollmentReposistory;
import com.project.software_project.entities.Course;
import com.project.software_project.entities.UserEnrollment;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.RequestBody;

import jakarta.servlet.http.HttpServletResponse;

@Service
public class DashconfigService {
    private static final Logger log = LoggerFactory.getLogger(DashconfigService.class);

    @Autowired
    private UserEnrollmentReposistory userEnrollmentReposistory;

    /**
     * Find all the courses the user is enrolled into to display basic level of data on the dashboard.
     * @param request - userID
     * @param response - List of courses that the user is enrolled in.
     * @return - List of courses
     */
    public ResponseEntity<DashconfigDto.DashconfigResponse> dashconfig(@RequestBody DashconfigDto.DashconfigRequest request, HttpServletResponse response) {
        DashconfigDto.DashconfigResponse configResponse = new DashconfigDto.DashconfigResponse();
        try {    
            List<UserEnrollment> userCourses = userEnrollmentReposistory.findAllByUserId(request.getUserId());
            
            List<Course> courses = userCourses.stream().map(UserEnrollment::getCourse).toList();
    
            configResponse.setCourseList(courses);
    
            return new ResponseEntity<>(configResponse, HttpStatus.OK);
        } catch (Exception e) {
            log.error("Exception in dashconfig \n {}", e, request);
            return new ResponseEntity<>(configResponse, HttpStatus.BAD_REQUEST);
        }
    }

}
