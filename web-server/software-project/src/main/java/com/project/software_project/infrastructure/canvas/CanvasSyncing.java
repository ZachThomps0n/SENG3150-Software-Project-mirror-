package com.project.software_project.infrastructure.canvas;

import java.io.InputStream;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.project.software_project.entities.Assignment;
import com.project.software_project.entities.Course;
import com.project.software_project.entities.CourseContent;
import com.project.software_project.infrastructure.canvas.CanvasFilesDto;
import com.project.software_project.infrastructure.storage.s3.S3Service;
import com.project.software_project.repositories.AssignmentRepository;
import com.project.software_project.repositories.CourseContentRepository;
import com.project.software_project.service.DashconfigService;

import org.springframework.http.client.ClientHttpResponse;

@Service
public class CanvasSyncing {
    private static final Logger log = LoggerFactory.getLogger(DashconfigService.class);


    @Autowired
    private CourseContentRepository courseContentRepository;

    @Autowired
    private AssignmentRepository assignmentRepository;

    @Autowired
    private CanvasService canvasService;

    @Autowired
    private S3Service s3Service;

    @Async("fileSyncExecutor")
    public void syncCanvasFiles(Course course) {        
        List<CanvasFilesDto> incomingCourseContent = canvasService.ListCourseFiles(course.getCourse_id().toString());
        
        List<CourseContent> currentCourseContent = courseContentRepository.findAllContentById(course.getCourse_id());

        Map<Long, CourseContent> dbMap = currentCourseContent.stream()
            .collect(Collectors.toMap(CourseContent::getCanvas_id, c -> c));

        for (CanvasFilesDto incoming : incomingCourseContent) {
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

                canvasService.<Void>downloadCourseFile(incoming.getUrl(), (ClientHttpResponse response) -> {
                    
                try (InputStream inputStream = response.getBody()) {
                        
                    long fileSize = response.getHeaders().getContentLength();
                        
                    if (fileSize <= 0) {
                        log.error("NOTICE: Incorrect file size in headers, check if file was inserted");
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
            } else if(c.getUpdatedAt().isAfter(present.getUpdatedAt())) {
                //Update file and/or remove file
            }
        }
    }

    @Async("fileSyncExecutor")
    public void syncCanvasAssignments(Course course) {
        List<CanvasAssessmentsDto> incomingAssignments = canvasService.ListCourseAssessments(course.getCourse_id().toString());

        List<Assignment> currentAssignments = assignmentRepository.findAllByCourseId(course.getCourse_id());

        System.out.println("incoming: \n" + incomingAssignments);
        System.out.println(currentAssignments);

        Map<Long, Assignment> dbMap = currentAssignments.stream()
            .collect(Collectors.toMap(Assignment::getAssignmentId, a -> a));

        
        for (CanvasAssessmentsDto incoming : incomingAssignments) {
            Assignment a = new Assignment();
            a.setCourse(course);
            a.setAssessmentName(incoming.getTitle());
            a.setCanvasId(incoming.getId());
            a.setDue_date(incoming.getDueDate().toLocalDateTime());
            a.setUnlock_at(incoming.getUnlockAt().toLocalDateTime());
            a.setLock_at(incoming.getLockAt().toLocalDateTime());
            a.setWeighting(incoming.getPointsPossible());
            a.setUpdatedAt(incoming.getUpdatedAt().toLocalDateTime());

            Assignment present = dbMap.get(a.getCanvasId());

            if(present == null) {
                assignmentRepository.save(a);
            } else if(a.getUpdatedAt().isAfter(present.getUpdatedAt())) {
                assignmentRepository.save(present); //Saves the new version
            }

        }
    }

    @Async("fileSyncExecutor")
    public void syncCanvasEnrollments(Course course) {

    }
}
