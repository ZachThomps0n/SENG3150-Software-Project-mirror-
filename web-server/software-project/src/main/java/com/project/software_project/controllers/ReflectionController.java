package com.project.software_project.controllers;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.project.software_project.dtos.ReflectionRequest;
import com.project.software_project.dtos.ReflectionResponse;
import com.project.software_project.service.ReflectionService;

@RestController
@RequestMapping("/api/reflections")
@CrossOrigin(origins = "http://localhost:5173")
public class ReflectionController {

    private final ReflectionService reflectionService;

    public ReflectionController(ReflectionService reflectionService) {
        this.reflectionService = reflectionService;
    }

    @PostMapping
    public ResponseEntity<ReflectionResponse> saveReflection(@RequestBody ReflectionRequest request) {
        return ResponseEntity.ok(reflectionService.saveReflection(request));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ReflectionResponse>> getUserReflections(@PathVariable Long userId) {
        return ResponseEntity.ok(reflectionService.getUserReflections(userId));
    }
}