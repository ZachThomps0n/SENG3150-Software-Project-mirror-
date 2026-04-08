package com.project.software_project.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.project.software_project.dtos.PlanActivityDto;
import com.project.software_project.entities.PlanActivity;
import com.project.software_project.entities.StudyPlan;
import com.project.software_project.repositories.PlanActivityRepository;
import com.project.software_project.repositories.StudyPlanRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PlanActivityService {

    private final PlanActivityRepository planActivityRepository;
    private final StudyPlanRepository studyPlanRepository;

    private PlanActivityDto.Response toResponse(PlanActivity activity) {
        PlanActivityDto.Response resp = new PlanActivityDto.Response();
        resp.setPlanActivityId(activity.getPlanActivityId());
        resp.setPlanId(activity.getStudyPlan().getPlanId());
        resp.setActivityName(activity.getActivityName());
        resp.setDurationMinutes(activity.getDurationMinutes());
        resp.setActivityOrder(activity.getActivityOrder());
        resp.setNote(activity.getNote());
        return resp;
    }

    public ResponseEntity<?> createActivity(PlanActivityDto.CreateRequest request) {
        if (request.getPlanId() == null ||
            request.getActivityName() == null ||
            request.getActivityName().isBlank() ||
            request.getDurationMinutes() == null ||
            request.getActivityOrder() == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Missing required fields");
        }

        StudyPlan plan = studyPlanRepository.findById(request.getPlanId()).orElse(null);
        if (plan == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Study plan not found");
        }

        PlanActivity activity = PlanActivity.builder()
                .studyPlan(plan)
                .activityName(request.getActivityName())
                .durationMinutes(request.getDurationMinutes())
                .activityOrder(request.getActivityOrder())
                .note(request.getNote())
                .build();

        PlanActivity saved = planActivityRepository.save(activity);
        return ResponseEntity.ok(toResponse(saved));
    }

    public ResponseEntity<?> updateActivity(PlanActivityDto.UpdateRequest request) {
        if (request.getPlanActivityId() == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Plan activity ID is required");
        }

        PlanActivity activity = planActivityRepository.findById(request.getPlanActivityId()).orElse(null);
        if (activity == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Plan activity not found");
        }

        if (request.getActivityName() != null) {
            activity.setActivityName(request.getActivityName());
        }
        if (request.getDurationMinutes() != null) {
            activity.setDurationMinutes(request.getDurationMinutes());
        }
        if (request.getActivityOrder() != null) {
            activity.setActivityOrder(request.getActivityOrder());
        }
        if (request.getNote() != null) {
            activity.setNote(request.getNote());
        }

        PlanActivity saved = planActivityRepository.save(activity);
        return ResponseEntity.ok(toResponse(saved));
    }

    public ResponseEntity<?> deleteActivity(Long planActivityId) {
        PlanActivity activity = planActivityRepository.findById(planActivityId).orElse(null);
        if (activity == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Plan activity not found");
        }

        planActivityRepository.delete(activity);
        return ResponseEntity.ok("Plan activity deleted");
    }

    public ResponseEntity<List<PlanActivityDto.Response>> listActivitiesForPlan(Long planId) {
        StudyPlan plan = studyPlanRepository.findById(planId).orElse(null);
        if (plan == null) {
            return ResponseEntity.ok(List.of());
        }

        List<PlanActivityDto.Response> activities = planActivityRepository
                .findByStudyPlan_PlanIdOrderByActivityOrderAsc(planId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(activities);
    }
}