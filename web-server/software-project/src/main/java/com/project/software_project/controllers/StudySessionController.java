package com.project.software_project.controllers;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.project.software_project.dtos.StudySessionDto;
import com.project.software_project.service.StudySessionService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/study-sessions")
@RequiredArgsConstructor
public class StudySessionController {

    private final StudySessionService studySessionService;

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

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteSession(
            @PathVariable("id") Long id,
            @RequestParam Long userId) {
        return studySessionService.deleteSession(id, userId);
    }

    @GetMapping
    public ResponseEntity<List<StudySessionDto.Response>> listSessions(@RequestParam Long userId) {
        return studySessionService.listSessionsForUser(userId);
    }

    @GetMapping("/templates")
    public ResponseEntity<List<StudySessionDto.Response>> listTemplates(@RequestParam Long userId) {
        return studySessionService.listTemplatesForUser(userId);
    }

    @PostMapping("/from-template")
    public ResponseEntity<?> createFromTemplate(@RequestBody StudySessionDto.CreateFromTemplateRequest request) {
        return studySessionService.createFromTemplate(request);
    }

    @PostMapping("/save-template")
    public ResponseEntity<?> saveAsTemplate(@RequestBody StudySessionDto.TemplateCreateRequest request) {
        return studySessionService.saveAsTemplate(request);
    }
}