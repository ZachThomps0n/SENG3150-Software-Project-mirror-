package com.project.software_project.service;


import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.stereotype.Service;

import com.project.software_project.dtos.DashconfigDto;
import com.project.software_project.repositories.CourseContentRepository;
import com.project.software_project.repositories.UserCoursesRepository;
import com.project.software_project.entities.Course;
import com.project.software_project.entities.CourseContent;
import com.project.software_project.entities.UserCourses;
import com.project.software_project.infrastructure.canvas.CanvasService;
import com.project.software_project.infrastructure.storage.s3.S3Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.web.bind.annotation.RequestBody;

import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class DashconfigService {
    private static final Logger log = LoggerFactory.getLogger(DashconfigService.class);

    private final String bucket = System.getProperty("AWS_BUCKET");

    @Autowired
    private final UserCoursesRepository userCoursesRepository;

    @Autowired
    private final CourseContentRepository courseContentRepository;

    @Autowired
    private final CanvasService canvasService;

    @Autowired
    private final S3Service s3Service;

    public ResponseEntity<DashconfigDto.DashconfigResponse> dashconfig(@RequestBody DashconfigDto.DashconfigRequest request, HttpServletResponse response) {
        DashconfigDto.DashconfigResponse configResponse = new DashconfigDto.DashconfigResponse();
        try {    
            List<UserCourses> userCourses = userCoursesRepository.findUsersCurrentCourses(request.getUserId());


            List<Course> courses = userCourses.stream().map(UserCourses::getCourse).toList();

            System.out.println(courses);

            for(int i = 0; i < courses.size(); i++) {
                syncCanvasFiles(courses.get(i));
            }
    
            configResponse.setCourseList(courses);
    
            return new ResponseEntity<>(configResponse, HttpStatus.OK);
        } catch (Exception e) {
            log.error("Exception in dashconfig \n {}", e, request);
            return new ResponseEntity<>(configResponse, HttpStatus.BAD_REQUEST);
        }
    }

    @Async("fileSyncExecutor")
    public void syncCanvasFiles(Course course) {        
        List<CourseContent> incomingCourseContent = canvasService.ListCourseFiles(course.getCourse_id().toString());

        List<CourseContent> currentCourseContent = courseContentRepository.findAllContentById(course.getCourse_id());

        System.out.println(incomingCourseContent);
        System.out.println("\n\n" + currentCourseContent);

        Map<Long, CourseContent> dbMap = currentCourseContent.stream()
            .collect(Collectors.toMap(CourseContent::getCanvas_id, c -> c));

        for (CourseContent incoming : incomingCourseContent) {
            CourseContent present = dbMap.get(incoming.getCanvas_id());

            if(present == null) {
                
                String key;
                
                do {
                    key = UUID.randomUUID().toString() + "-" + incoming.getFileName();
                } while(false); //Check for Dup Key
                
                String uploadURL = s3Service.generatePutURL(bucket, key, incoming.getContentType());
                
                incoming.setS3Key(key);

                courseContentRepository.save(incoming);
                //Call another method to PUT object into s3 bucket
            } else if(incoming.getUpdatedAt().isAfter(present.getUpdatedAt())) {
                //Update file
            }
        }


        System.out.println("Check course: " + course);
    }
}
