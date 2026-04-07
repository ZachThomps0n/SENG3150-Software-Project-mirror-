package com.project.software_project.controllers;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.project.software_project.dtos.PlanActivityDto;
import com.project.software_project.service.PlanActivityService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/plan-activities")
@RequiredArgsConstructor
public class PlanActivityController {

    private final PlanActivityService planActivityService;

    @PostMapping
    public ResponseEntity<?> createActivity(@RequestBody PlanActivityDto.CreateRequest request) {
        return planActivityService.createActivity(request);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateActivity(
            @PathVariable("id") Long id,
            @RequestBody PlanActivityDto.UpdateRequest request) {
        request.setPlanActivityId(id);
        return planActivityService.updateActivity(request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteActivity(@PathVariable("id") Long id) {
        return planActivityService.deleteActivity(id);
    }

    @GetMapping
    public ResponseEntity<List<PlanActivityDto.Response>> listActivitiesForPlan(@RequestParam Long planId) {
        return planActivityService.listActivitiesForPlan(planId);
    }
}