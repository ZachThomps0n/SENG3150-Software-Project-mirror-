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

// This controller handles all API endpoints related to activities within a study plan, allowing users to create, update, delete, and list activities associated with their study plans.

public class PlanActivityController {

    private final PlanActivityService planActivityService;

    // Endpoint to create a new activity within a study plan. It receives a CreateRequest DTO containing the details of the activity to be created and returns a response indicating success or failure.
    @PostMapping
    public ResponseEntity<?> createActivity(@RequestBody PlanActivityDto.CreateRequest request) {
        return planActivityService.createActivity(request);
    }
  // Endpoint to update an existing activity within a study plan. It takes the activity ID as a path variable and an UpdateRequest DTO with the updated details, then returns a response indicating the outcome of the update operation.
    @PutMapping("/{id}")
    public ResponseEntity<?> updateActivity(
            @PathVariable("id") Long id,
            @RequestBody PlanActivityDto.UpdateRequest request) {
        request.setPlanActivityId(id);
        return planActivityService.updateActivity(request);
    }
// Endpoint to delete an activity from a study plan. It takes the activity ID as a path variable and returns a response indicating whether the deletion was successful.
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteActivity(@PathVariable("id") Long id) {
        return planActivityService.deleteActivity(id);
    }
// Endpoint to list all activities associated with a specific study plan. It takes the plan ID as a request parameter and returns a list of activities in that plan.
    @GetMapping
    public ResponseEntity<List<PlanActivityDto.Response>> listActivitiesForPlan(@RequestParam Long planId) {
        return planActivityService.listActivitiesForPlan(planId);
    }
}