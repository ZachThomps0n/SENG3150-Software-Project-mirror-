package com.project.software_project.controllers;

import java.util.List;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.project.software_project.dtos.ReflectionRequest;
import com.project.software_project.dtos.ReflectionResponse;
import com.project.software_project.service.ReflectionService;

@RestController
@RequestMapping("/api/reflections")
@CrossOrigin(origins = "http://localhost:5173")
public class ReflectionController {
    // This controller handles API endpoints related to user reflections on their study sessions. It allows users to save new reflections and retrieve their past reflections for review and analysis.

    private final ReflectionService reflectionService;
// Constructor injection of the ReflectionService to handle the business logic for saving and retrieving reflections.
    public ReflectionController(ReflectionService reflectionService) {
        this.reflectionService = reflectionService;
    }
// Endpoint to save a new reflection. It receives a ReflectionRequest DTO containing the details of the reflection to be saved and returns a ReflectionResponse DTO with the saved reflection details.
    @PostMapping
    public ResponseEntity<ReflectionResponse> saveReflection(@Valid @RequestBody ReflectionRequest request) {
        return ResponseEntity.ok(reflectionService.saveReflection(request));
    }
// Endpoint to retrieve all reflections for a specific user. It takes the user ID as a path variable and returns a list of ReflectionResponse DTOs representing the user's past reflections.
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ReflectionResponse>> getUserReflections(@PathVariable Long userId) {
        return ResponseEntity.ok(reflectionService.getUserReflections(userId));
    }

}