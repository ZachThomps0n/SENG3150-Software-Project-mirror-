package com.project.software_project.controllers;

import java.util.List;

<<<<<<< HEAD
=======
import org.springframework.beans.factory.annotation.Autowired;
>>>>>>> 544075a (Upload study sessions, and activities based and provide activities from the recently inserted sessions ID)
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.project.software_project.dtos.SessionActivityDto;
import com.project.software_project.service.SessionActivityService;

<<<<<<< HEAD
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/session-activities")
@RequiredArgsConstructor
public class SessionActivityController {

    private final SessionActivityService sessionActivityService;

    @PostMapping
=======

@RestController
@RequestMapping("/api/session-activities")
public class SessionActivityController {

        public SessionActivityController() {
        System.out.println("SessionActivityController loaded"); // add this
    }

    @Autowired
    private SessionActivityService sessionActivityService;

    @PostMapping("/createActivity")
>>>>>>> 544075a (Upload study sessions, and activities based and provide activities from the recently inserted sessions ID)
    public ResponseEntity<?> createActivity(@RequestBody SessionActivityDto.CreateRequest request) {
        return sessionActivityService.createActivity(request);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateActivity(
            @PathVariable("id") Long id,
            @RequestBody SessionActivityDto.UpdateRequest request) {
        request.setSessionActivityId(id);
        return sessionActivityService.updateActivity(request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteActivity(@PathVariable("id") Long id) {
        return sessionActivityService.deleteActivity(id);
    }

    @GetMapping
    public ResponseEntity<List<SessionActivityDto.Response>> listActivitiesForSession(@RequestParam Long sessionId) {
        return sessionActivityService.listActivitiesForSession(sessionId);
    }

    @PostMapping("/{id}/complete")
    public ResponseEntity<?> markActivityComplete(@PathVariable("id") Long id) {
        return sessionActivityService.markActivityComplete(id);
    }

    @PostMapping("/{id}/incomplete")
    public ResponseEntity<?> markActivityIncomplete(@PathVariable("id") Long id) {
        return sessionActivityService.markActivityIncomplete(id);
    }
}