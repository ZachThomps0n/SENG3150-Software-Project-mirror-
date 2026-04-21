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

    // This controller manages API endpoints related to study plans, allowing users to create, update, delete, and list their study plans, as well as start study sessions based on those plans.

    private final StudyPlanService studyPlanService;
// Constructor injection of the StudyPlanService to handle the business logic for managing study plans.
    @PostMapping
    public ResponseEntity<?> createPlan(@RequestBody StudyPlanDto.CreateRequest request) {
        return studyPlanService.createPlan(request);
    }
// Endpoint to update an existing study plan. It takes the plan ID as a path variable and an UpdateRequest DTO with the updated details, then returns a response indicating the outcome of the update operation.
    @PutMapping("/{id}")
    public ResponseEntity<?> updatePlan(
            @PathVariable("id") Long id,
            @RequestBody StudyPlanDto.UpdateRequest request) {
        request.setPlanId(id);
        return studyPlanService.updatePlan(request);
    }
// Endpoint to delete a study plan. It takes the plan ID as a path variable and the user ID as a request parameter, then returns a response indicating whether the deletion was successful.
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletePlan(
            @PathVariable("id") Long id,
            @RequestParam Long userId) {
        return studyPlanService.deletePlan(id, userId);
    }
// Endpoint to list all study plans for a specific user. It takes the user ID as a request parameter and returns a list of StudyPlanDto.Response DTOs representing the user's study plans.
    @GetMapping
    public ResponseEntity<List<StudyPlanDto.Response>> listPlans(@RequestParam Long userId) {
        return studyPlanService.listPlansForUser(userId);
    }
// Endpoint to retrieve a specific study plan by its ID. It takes the plan ID as a path variable and the user ID as a request parameter, then returns a StudyPlanDto.Response DTO with the details of the requested study plan.
    @GetMapping("/{id}")
    public ResponseEntity<StudyPlanDto.Response> getPlanById(
            @PathVariable("id") Long id,
            @RequestParam Long userId) {
        return studyPlanService.getPlanById(id, userId);
    }
// Endpoint to start a new study session based on a specific study plan. It takes the plan ID as a path variable and the user ID as a request parameter, then returns a response indicating whether the session was successfully started.
    @PostMapping("/{id}/start-session")
    public ResponseEntity<?> startSessionFromPlan(
            @PathVariable("id") Long id,
            @RequestParam Long userId) {
        return studyPlanService.startSessionFromPlan(id, userId);
    }
}