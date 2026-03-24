package com.project.software_project.service;

import java.util.List;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.stereotype.Service;

import com.project.software_project.dtos.DashconfigDto;
import com.project.software_project.repositories.UserCoursesRepository;
import com.project.software_project.repositories.UserEnrollmentReposistory;
import com.project.software_project.entities.Course;
import com.project.software_project.entities.UserCourses;
<<<<<<< HEAD
// import com.project.software_project.infrastructure.canvas.CanvasSyncing;
=======
import com.project.software_project.entities.UserEnrollment;
import com.project.software_project.infrastructure.canvas.CanvasSyncing;
>>>>>>> bfc43b4953679e097ecb246ace3f67a4a261a0e6

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.RequestBody;

import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class DashconfigService {
    private static final Logger log = LoggerFactory.getLogger(DashconfigService.class);

    @Autowired
    private UserCoursesRepository userCoursesRepository;

    @Autowired
    private UserEnrollmentReposistory userEnrollmentReposistory;

    public ResponseEntity<DashconfigDto.DashconfigResponse> dashconfig(@RequestBody DashconfigDto.DashconfigRequest request, HttpServletResponse response) {
        DashconfigDto.DashconfigResponse configResponse = new DashconfigDto.DashconfigResponse();
        try {    
            // List<UserCourses> userCourses = userCoursesRepository.findUsersCurrentCourses(request.getUserId());
            List<UserEnrollment> userCourses = userEnrollmentReposistory.findAllByUserId(request.getUserId());
            System.out.println(userCourses);
            List<Course> courses = userCourses.stream().map(UserEnrollment::getCourse).toList();
    
            configResponse.setCourseList(courses);
    
            return new ResponseEntity<>(configResponse, HttpStatus.OK);
        } catch (Exception e) {
            log.error("Exception in dashconfig \n {}", e, request);
            return new ResponseEntity<>(configResponse, HttpStatus.BAD_REQUEST);
        }
    }


}
