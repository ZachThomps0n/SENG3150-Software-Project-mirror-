package com.project.software_project.infrastructure.canvas;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.project.software_project.entities.Course;
import com.project.software_project.repositories.CourseRepository;

@Component
@EnableScheduling
@ConditionalOnProperty(prefix = "app.sync", name = "enabled", havingValue = "true")
public class CanvasSyncingWorker {
    
    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private CanvasSyncing canvasSyncing;

    //Sync all the information to do with coruses per course.
    @Scheduled(fixedDelay = 900000)
    public void scheduleCanvasSync() {
        List<Course> courses = courseRepository.findAll();

        //Sync courses files, assignments, and users
        for(Course course : courses) {
            canvasSyncing.syncCanvasFiles(course);
            canvasSyncing.syncCanvasAssignments(course);
            canvasSyncing.syncCanvasEnrollments(course);
        }
    }
}
