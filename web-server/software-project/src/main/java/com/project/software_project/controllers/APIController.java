package com.project.software_project.controllers;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.project.software_project.dtos.LoginRequest;
import com.project.software_project.dtos.SignupRequest;
import com.project.software_project.dtos.StudySessionDto;
import com.project.software_project.infrastructure.openAI.SessionGenerator;
import com.project.software_project.service.AIChatsService;
import com.project.software_project.service.DashconfigService;
import com.project.software_project.service.FileService;
import com.project.software_project.service.LoginService;
import com.project.software_project.dtos.AIChatsDto;
import com.project.software_project.dtos.DashconfigDto;
import com.project.software_project.dtos.FileDto;


import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestParam;



@RestController
@RequestMapping("/api")
public class APIController {

    @Autowired
    private LoginService loginService;

    @Autowired
    private FileService fileService;

    @Autowired
    private DashconfigService dashconfigService;

    @Autowired
    private SessionGenerator sessionGenerator;

    @Autowired
    private AIChatsService aiChatsService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request, HttpServletResponse response) {
        return loginService.login(request, response);
    }

    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody SignupRequest request, HttpServletResponse response) {
        return loginService.signup(request, response);
    }

    @PostMapping("/uploadFile")
    public ResponseEntity<?> uploadFile(@RequestBody FileDto.UploadRequest request, HttpServletResponse response) {
        return fileService.uploadFile(request, response);
    }

    @GetMapping("/retrieveUserFile")
    public ResponseEntity<?> retrieveUserFile(@ModelAttribute FileDto.RetrieveRequest request, HttpServletResponse response) {
        return fileService.retrieveUserFile(request, response);
    }

    @GetMapping("/retrieveCourseFile")
    public ResponseEntity<?> retrieveCourseFile(@ModelAttribute FileDto.RetrieveRequest request, HttpServletResponse response) {
        return fileService.retrieveCourseFile(request, response);
    }

    @GetMapping("/retrieveUnkownFileType")
    public ResponseEntity<?> retrieveUnkownFileType(@ModelAttribute FileDto.RetrieveRequest request, HttpServletResponse response) {
        return fileService.retrieveUnkownFile(request, response);
    }
    

    @GetMapping("/allUserFiles")
    public ResponseEntity<?> allUserFiles(FileDto.RetrieveAllRequest request, HttpServletResponse response) {
        return fileService.retrieveAllUserFiles(request, response);
    }

    @GetMapping("/allCourseFiles")
    public ResponseEntity<?> allCourseFiles(FileDto.RetrieveAllRequest request, HttpServletResponse response) {
        return fileService.retrieveAllCourseFiles(request, response);
    }

    @GetMapping("/dashconfig")
    public ResponseEntity<?> getDashConfig(@ModelAttribute DashconfigDto.DashconfigRequest request, HttpServletResponse response) {
        return dashconfigService.dashconfig(request, response);
    }   

    @PostMapping("/deleteUserFile")
    public ResponseEntity<?> deleteUserFiles(@RequestBody FileDto.ModifyRequest request, HttpServletResponse response) {
        return fileService.deleteUserFile(request, response);
    }

    @PostMapping("/renameUserFile")
    public ResponseEntity<?> renameUserFile(@RequestBody FileDto.ModifyRequest request, HttpServletResponse response) {
        return fileService.renameUserFile(request, response);
    }

    @PostMapping("/generate-session-suggestion")
    public ResponseEntity<?> generateSessionSuggestion(@RequestBody StudySessionDto.GenerateSessionRequest request) {
        return sessionGenerator.generateSessionSuggestion(request);
    }

    @PostMapping("/ai-guided-chat")
    public ResponseEntity<?> aiGuidedChat(@RequestBody AIChatsDto.AiGuidedChatRequest request) {
        return aiChatsService.guidedChats(request);
    }
    
    
}


