package com.project.software_project.controllers;

import java.util.List;

import org.hibernate.annotations.Fetch;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.project.software_project.dtos.StudySessionDto;
import com.project.software_project.service.StudyPlanService;
import com.project.software_project.service.StudySessionService;
import com.project.software_project.service.StudyPlanService;

import lombok.RequiredArgsConstructor;


@RestController
@RequestMapping("/api/study-sessions")
@RequiredArgsConstructor
public class StudySessionController {

    // This controller manages API endpoints related to study sessions, allowing users to create, update, delete, and list their study sessions, as well as mark sessions as complete and save sessions as study plans.

    @Autowired
    private StudySessionService studySessionService;

    private final StudyPlanService studyPlanService;

// Endpoint to create a new study session. It receives a CreateRequest DTO containing the details of the session to be created and returns a response indicating success or failure.
    @PostMapping
    public ResponseEntity<?> createSession(@RequestBody StudySessionDto.CreateRequest request) {
        return studySessionService.createSession(request);
    }
// Endpoint to update an existing study session. It takes the session ID as a path variable and an UpdateRequest DTO with the updated details, then returns a response indicating the outcome of the update operation.
    @PutMapping("/{id}")
    public ResponseEntity<?> updateSession(
            @PathVariable("id") Long id,
            @RequestBody StudySessionDto.UpdateRequest request) {
        request.setSessionId(id);
        return studySessionService.updateSession(request);
    }
    // Endpoint to list all study sessions for a specific user. It takes the user ID as a request parameter and returns a list of StudySessionDto.Response DTOs representing the user's study sessions.
    @GetMapping
    public ResponseEntity<List<StudySessionDto.Response>> listSessions(@RequestParam Long userId) {
        return studySessionService.listSessionsForUser(userId);
    }
// Endpoint to retrieve a specific study session by its ID. It takes the session ID as a path variable and the user ID as a request parameter, then returns a StudySessionDto.Response DTO with the details of the requested study session.
    @GetMapping("/{id}")
    public ResponseEntity<StudySessionDto.Response> getSessionById(
            @PathVariable("id") Long id,
            @RequestParam Long userId) {
        return studySessionService.getSessionById(id, userId);
    }
// Endpoint to mark a study session as complete. It takes the session ID as a path variable and the user ID as a request parameter, then returns a response indicating whether the operation was successful.
    @PostMapping("/{id}/complete")
    public ResponseEntity<?> completeSession(
            @PathVariable("id") Long id,
            @RequestParam Long userId) {
        return studySessionService.completeSession(id, userId);
    }
    // Endpoint to delete a study session. It takes the session ID as a path variable and the user ID as a request parameter, then returns a response indicating whether the deletion was successful.
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteSession(
            @PathVariable("id") Long id,
            @RequestParam Long userId) {
        return studySessionService.deleteSession(id, userId);
    }
// Endpoint to save a study session as a new study plan. It takes the session ID as a path variable and the user ID as a request parameter, then returns a response indicating whether the session was successfully saved as a plan.
    @PostMapping("/{id}/save-as-plan")
    public ResponseEntity<?> saveSessionAsPlan(
            @PathVariable("id") Long id,
            @RequestParam Long userId) {
        return studyPlanService.saveSessionAsPlan(id, userId);
    }

}