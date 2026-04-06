package com.project.software_project.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.project.software_project.dtos.SessionActivityDto;
import com.project.software_project.service.SessionActivityService;


@RestController
@RequestMapping("/api/session-activities")
public class SessionActivityController {

    @Autowired
    private SessionActivityService sessionActivityService;

    @PostMapping("/createActivity")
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