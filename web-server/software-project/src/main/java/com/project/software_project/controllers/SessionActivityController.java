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

    // This controller manages API endpoints related to activities within a study session. It allows users to create, update, delete, and list activities associated with their study sessions, as well as mark activities as complete or incomplete.

    @Autowired
    private SessionActivityService sessionActivityService;
// Constructor injection of the SessionActivityService to handle the business logic for managing session activities.
    @PostMapping
    public ResponseEntity<?> createActivity(@RequestBody SessionActivityDto.CreateRequest request) {
        return sessionActivityService.createActivity(request);
    }
// Endpoint to update an existing activity within a study session. It takes the activity ID as a path variable and an UpdateRequest DTO with the updated details, then returns a response indicating the outcome of the update operation.
    @PutMapping("/{id}")
    public ResponseEntity<?> updateActivity(
            @PathVariable("id") Long id,
            @RequestBody SessionActivityDto.UpdateRequest request) {
        request.setSessionActivityId(id);
        return sessionActivityService.updateActivity(request);
    }
// Endpoint to delete an activity from a study session. It takes the activity ID as a path variable and returns a response indicating whether the deletion was successful.
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteActivity(@PathVariable("id") Long id) {
        return sessionActivityService.deleteActivity(id);
    }
// Endpoint to list all activities associated with a specific study session. It takes the session ID as a request parameter and returns a list of activities in that session.
    @GetMapping
    public ResponseEntity<List<SessionActivityDto.Response>> listActivitiesForSession(@RequestParam Long sessionId) {
        return sessionActivityService.listActivitiesForSession(sessionId);
    }
// Endpoint to mark an activity as complete. It takes the activity ID as a path variable and returns a response indicating whether the operation was successful.
    @PostMapping("/{id}/complete")
    public ResponseEntity<?> markActivityComplete(@PathVariable("id") Long id) {
        return sessionActivityService.markActivityComplete(id);
    }
// Endpoint to mark an activity as incomplete. It takes the activity ID as a path variable and returns a response indicating whether the operation was successful.
    @PostMapping("/{id}/incomplete")
    public ResponseEntity<?> markActivityIncomplete(@PathVariable("id") Long id) {
        return sessionActivityService.markActivityIncomplete(id);
    }
}