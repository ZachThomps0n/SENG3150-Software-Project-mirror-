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

    @Autowired
    private StudySessionService studySessionService;

    private final StudyPlanService studyPlanService;


    @PostMapping
    public ResponseEntity<?> createSession(@RequestBody StudySessionDto.CreateRequest request) {
        return studySessionService.createSession(request);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateSession(
            @PathVariable("id") Long id,
            @RequestBody StudySessionDto.UpdateRequest request) {
        request.setSessionId(id);
        return studySessionService.updateSession(request);
    }
    
    @GetMapping
    public ResponseEntity<List<StudySessionDto.Response>> listSessions(@RequestParam Long userId) {
        return studySessionService.listSessionsForUser(userId);
    }

    @GetMapping("/{id}")
    public ResponseEntity<StudySessionDto.Response> getSessionById(
            @PathVariable("id") Long id,
            @RequestParam Long userId) {
        return studySessionService.getSessionById(id, userId);
    }

    @PostMapping("/{id}/complete")
    public ResponseEntity<?> completeSession(
            @PathVariable("id") Long id,
            @RequestParam Long userId) {
        return studySessionService.completeSession(id, userId);
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteSession(
            @PathVariable("id") Long id,
            @RequestParam Long userId) {
        return studySessionService.deleteSession(id, userId);
    }

    @PostMapping("/{id}/save-as-plan")
    public ResponseEntity<?> saveSessionAsPlan(
            @PathVariable("id") Long id,
            @RequestParam Long userId) {
        return studyPlanService.saveSessionAsPlan(id, userId);
    }

}