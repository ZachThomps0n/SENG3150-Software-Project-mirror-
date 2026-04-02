package com.project.software_project.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.project.software_project.dtos.StudySessionDto;
import com.project.software_project.service.StudySessionService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/study-sessions")
@RequiredArgsConstructor
public class StudySessionController {

    @Autowired
    private StudySessionService studySessionService;


    @PostMapping("/createSession")
    public ResponseEntity<?> createSession(@RequestBody StudySessionDto.CreateRequest request) {
        System.out.println(request);
        return studySessionService.createSession(request);
    }

    // @PutMapping("/{id}")
    // public ResponseEntity<?> updateSession(
    //         @PathVariable("id") Long id,
    //         @RequestBody StudySessionDto.UpdateRequest request) {
    //     request.setSessionId(id);
    //     return studySessionService.updateSession(request);
    // }
    
    @GetMapping
    public ResponseEntity<List<StudySessionDto.Response>> listSessions(@RequestParam Long userId) {
        return studySessionService.listSessionsForUser(userId);
    }

<<<<<<< HEAD
    @GetMapping("/{id}")
    public ResponseEntity<StudySessionDto.Response> getSessionById(
            @PathVariable("id") Long id,
            @RequestParam Long userId) {
        return studySessionService.getSessionById(id, userId);
    }
=======
    // @GetMapping("/templates")
    // public ResponseEntity<List<StudySessionDto.Response>> listTemplates(@RequestParam Long userId) {
    //     return studySessionService.listTemplatesForUser(userId);
    // }
>>>>>>> 54e89e8 (Adjust study sessions to better suite our requirements and defintions, and save AI suggesstions into the DB)

<<<<<<< HEAD
    @PostMapping("/{id}/complete")
    public ResponseEntity<?> completeSession(
            @PathVariable("id") Long id,
            @RequestParam Long userId) {
        return studySessionService.completeSession(id, userId);
    }
=======
    // @PostMapping("/from-template")
    // public ResponseEntity<?> createFromTemplate(@RequestBody StudySessionDto.CreateFromTemplateRequest request) {
    //     return studySessionService.createFromTemplate(request);
    // }

    // @PostMapping("/save-template")
    // public ResponseEntity<?> saveAsTemplate(@RequestBody StudySessionDto.TemplateCreateRequest request) {
    //     return studySessionService.saveAsTemplate(request);
    // }
>>>>>>> 88f14f6 (Study session writting, matched DS with group with required additions (Course))
    
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteSession(
            @PathVariable("id") Long id,
            @RequestParam Long userId) {
        return studySessionService.deleteSession(id, userId);
    }

}