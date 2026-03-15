package com.project.software_project.service;


import java.io.InputStream;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.core.io.Resource;



import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.stereotype.Service;

import com.project.software_project.dtos.DashconfigDto;
import com.project.software_project.repositories.CourseContentRepository;
import com.project.software_project.repositories.CourseRepository;
import com.project.software_project.repositories.UserCoursesRepository;
import com.project.software_project.entities.Course;
import com.project.software_project.entities.CourseContent;
import com.project.software_project.entities.UserCourses;
import com.project.software_project.infrastructure.canvas.CanvasFilesDto;
import com.project.software_project.infrastructure.canvas.CanvasService;
import com.project.software_project.infrastructure.storage.s3.S3Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.scheduling.annotation.Async;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.client.RestTemplate;

import org.springframework.web.client.ResponseExtractor;
import org.springframework.http.client.ClientHttpResponse;

import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class DashconfigService {
    private static final Logger log = LoggerFactory.getLogger(DashconfigService.class);

    private final String bucket = System.getProperty("AWS_BUCKET");

    @Autowired
    private UserCoursesRepository userCoursesRepository;

    @Autowired
    private CourseContentRepository courseContentRepository;

    @Autowired
    private CanvasService canvasService;

    @Autowired
    private S3Service s3Service;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private CourseRepository courseRepository;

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
        List<CanvasFilesDto> incomingCourseContent = canvasService.ListCourseFiles(course.getCourse_id().toString());

        List<CourseContent> currentCourseContent = courseContentRepository.findAllContentById(course.getCourse_id());

        System.out.println(incomingCourseContent);
        System.out.println("\n\n" + currentCourseContent);

        Map<Long, CourseContent> dbMap = currentCourseContent.stream()
            .collect(Collectors.toMap(CourseContent::getCanvas_id, c -> c));

        for (CanvasFilesDto incoming : incomingCourseContent) {
            // Course course = courseRepository.getReferenceById(Long.parseLong(course.getCourse_id().toString()));

            CourseContent c = new CourseContent();
            c.setCourse(course);
            c.setDisplayName(incoming.getDisplayName());
            c.setFileName(incoming.getFilename());
            c.setContentType(incoming.getContentType());
            c.setFileSize(incoming.getSize());
            c.setCanvas_id(incoming.getId());
            c.setUpdatedAt(incoming.getUpdatedAt().toLocalDateTime());



            CourseContent present = dbMap.get(c.getCanvas_id());

            if(present == null) {
                String key;
                
                do {
                    key = UUID.randomUUID().toString() + "-" + c.getFileName();
                } while(false); //Check for Dup Key
                
                String uploadURL = s3Service.generatePutURL(bucket, key, c.getContentType());

                // ResponseEntity<Resource> fileResponse = ;
                canvasService.<Void>downloadCourseFile(incoming.getUrl(), (ClientHttpResponse response) -> {
                    
                    //Potentially add Nginx or Dory!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!
                    try (InputStream inputStream = response.getBody()) {
                        
                        long fileSize = response.getHeaders().getContentLength();
                        
                        if (fileSize <= 0) {
                            System.out.println("INcorrect file size in headers");
                            fileSize = c.getFileSize();
                        }

                        c.setFileSize(fileSize);
                        s3Service.putObject(c, inputStream, key);
                        c.setS3Key(key);

                        courseContentRepository.save(c);
                    } catch (Exception e) {
                        log.error("Failed to download file from canvas", e);
                    }
                    return null;
                });


                //Call another method to PUT object into s3 bucket
            } else if(c.getUpdatedAt().isAfter(present.getUpdatedAt())) {
                //Update file
            }
        }
    }
}
