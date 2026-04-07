package com.project.software_project.controllers;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.project.software_project.dtos.StudyPlanDto;
import com.project.software_project.service.StudyPlanService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/plans")
@RequiredArgsConstructor
public class StudyPlanController {

    private final StudyPlanService studyPlanService;

    @PostMapping
    public ResponseEntity<?> createPlan(@RequestBody StudyPlanDto.CreateRequest request) {
        return studyPlanService.createPlan(request);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updatePlan(
            @PathVariable("id") Long id,
            @RequestBody StudyPlanDto.UpdateRequest request) {
        request.setPlanId(id);
        return studyPlanService.updatePlan(request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletePlan(
            @PathVariable("id") Long id,
            @RequestParam Long userId) {
        return studyPlanService.deletePlan(id, userId);
    }

    @GetMapping
    public ResponseEntity<List<StudyPlanDto.Response>> listPlans(@RequestParam Long userId) {
        return studyPlanService.listPlansForUser(userId);
    }

    @GetMapping("/{id}")
    public ResponseEntity<StudyPlanDto.Response> getPlanById(
            @PathVariable("id") Long id,
            @RequestParam Long userId) {
        return studyPlanService.getPlanById(id, userId);
    }

    @PostMapping("/{id}/start-session")
    public ResponseEntity<?> startSessionFromPlan(
            @PathVariable("id") Long id,
            @RequestParam Long userId) {
        return studyPlanService.startSessionFromPlan(id, userId);
    }
}