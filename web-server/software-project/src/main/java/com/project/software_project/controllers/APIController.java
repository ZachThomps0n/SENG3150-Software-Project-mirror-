package com.project.software_project.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.project.software_project.dtos.LoginRequest;
import com.project.software_project.dtos.SignupRequest;
import com.project.software_project.service.FileService;
import com.project.software_project.service.LoginService;
import com.project.software_project.dtos.FileDto;


import jakarta.servlet.http.HttpServletResponse;


@RestController
public class APIController {

    @Autowired
    private LoginService loginService;

    @Autowired
    private FileService fileService;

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
        //TODO: process POST request
        
        return fileService.uploadFile(request, response);
    }
    
}
