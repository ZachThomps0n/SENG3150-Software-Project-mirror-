package com.project.software_project.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.project.software_project.dtos.StudyPlanDto;
import com.project.software_project.dtos.StudySessionDto;
import com.project.software_project.entities.PlanActivity;
import com.project.software_project.entities.SessionActivity;
import com.project.software_project.entities.StudyPlan;
import com.project.software_project.entities.StudySession;
import com.project.software_project.entities.User;
import com.project.software_project.repositories.PlanActivityRepository;
import com.project.software_project.repositories.SessionActivityRepository;
import com.project.software_project.repositories.StudyPlanRepository;
import com.project.software_project.repositories.StudySessionRepository;
import com.project.software_project.repositories.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class StudyPlanService {

    private final StudyPlanRepository studyPlanRepository;
    private final PlanActivityRepository planActivityRepository;
    private final StudySessionRepository studySessionRepository;
    private final SessionActivityRepository sessionActivityRepository;
    private final UserRepository userRepository;

    private StudyPlanDto.Response toResponse(StudyPlan plan) {
        StudyPlanDto.Response resp = new StudyPlanDto.Response();
        resp.setPlanId(plan.getPlanId());
        resp.setUserId(plan.getUser().getUserId());
        resp.setTitle(plan.getTitle());
        resp.setGoal(plan.getGoal());
        resp.setNote(plan.getNote());
        resp.setTotalMinutes(plan.getTotalMinutes());
        resp.setCreatedAt(plan.getCreatedAt());
        resp.setSessionsCompleted(
                studySessionRepository.countByPlanIdAndStatus(plan.getPlanId(), "COMPLETED")
        );
        return resp;
    }

    public ResponseEntity<?> createPlan(StudyPlanDto.CreateRequest request) {
        if (request.getUserId() == null ||
            request.getTitle() == null ||
            request.getTitle().isBlank() ||
            request.getTotalMinutes() == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Missing required fields");
        }

        User user = userRepository.findById(request.getUserId()).orElse(null);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("User not found");
        }

        StudyPlan plan = StudyPlan.builder()
                .user(user)
                .title(request.getTitle())
                .goal(request.getGoal())
                .note(request.getNote())
                .totalMinutes(request.getTotalMinutes())
                .createdAt(LocalDateTime.now())
                .build();

        StudyPlan saved = studyPlanRepository.save(plan);
        return ResponseEntity.ok(toResponse(saved));
    }

    public ResponseEntity<?> updatePlan(StudyPlanDto.UpdateRequest request) {
        if (request.getPlanId() == null || request.getUserId() == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Missing required fields");
        }

        StudyPlan plan = studyPlanRepository.findById(request.getPlanId()).orElse(null);
        if (plan == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Plan not found");
        }

        if (!plan.getUser().getUserId().equals(request.getUserId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Not your plan");
        }

        if (request.getTitle() != null) {
            plan.setTitle(request.getTitle());
        }
        if (request.getGoal() != null) {
            plan.setGoal(request.getGoal());
        }
        if (request.getNote() != null) {
            plan.setNote(request.getNote());
        }
        if (request.getTotalMinutes() != null) {
            plan.setTotalMinutes(request.getTotalMinutes());
        }

        StudyPlan saved = studyPlanRepository.save(plan);
        return ResponseEntity.ok(toResponse(saved));
    }

    public ResponseEntity<?> deletePlan(Long planId, Long userId) {
        StudyPlan plan = studyPlanRepository.findById(planId).orElse(null);
        if (plan == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Plan not found");
        }

        if (!plan.getUser().getUserId().equals(userId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Not your plan");
        }

        studyPlanRepository.delete(plan);
        return ResponseEntity.ok("Plan deleted");
    }

    public ResponseEntity<List<StudyPlanDto.Response>> listPlansForUser(Long userId) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return ResponseEntity.ok(List.of());
        }

        List<StudyPlanDto.Response> plans = studyPlanRepository
                .findByUserOrderByCreatedAtDesc(user)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(plans);
    }

    public ResponseEntity<StudyPlanDto.Response> getPlanById(Long planId, Long userId) {
        StudyPlan plan = studyPlanRepository.findById(planId).orElse(null);

        if (plan == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        if (!plan.getUser().getUserId().equals(userId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return ResponseEntity.ok(toResponse(plan));
    }

    public ResponseEntity<?> startSessionFromPlan(Long planId, Long userId) {
        StudyPlan plan = studyPlanRepository.findById(planId).orElse(null);
        if (plan == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Plan not found");
        }

        if (!plan.getUser().getUserId().equals(userId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Not your plan");
        }

        StudySession session = StudySession.builder()
                .planId(plan.getPlanId())
                .user(plan.getUser())
                .title(plan.getTitle())
                .status("ACTIVE")
                .startedAt(LocalDateTime.now())
                .totalMinutes(plan.getTotalMinutes())
                .build();

        StudySession savedSession = studySessionRepository.save(session);

        List<PlanActivity> planActivities =
                planActivityRepository.findByStudyPlan_PlanIdOrderByActivityOrderAsc(planId);

        for (PlanActivity planActivity : planActivities) {
            SessionActivity sessionActivity = SessionActivity.builder()
                    .studySession(savedSession)
                    .activityName(planActivity.getActivityName())
                    .durationMinutes(planActivity.getDurationMinutes())
                    .activityOrder(planActivity.getActivityOrder())
                    .note(planActivity.getNote())
                    .isCompleted(false)
                    .build();

            sessionActivityRepository.save(sessionActivity);
        }

        StudySessionDto.Response response = new StudySessionDto.Response();
        response.setSessionId(savedSession.getSessionId());
        response.setPlanId(savedSession.getPlanId());
        response.setUserId(savedSession.getUser().getUserId());
        response.setTitle(savedSession.getTitle());
        response.setStatus(savedSession.getStatus());
        response.setStartedAt(savedSession.getStartedAt());
        response.setCompletedAt(savedSession.getCompletedAt());
        response.setTotalMinutes(savedSession.getTotalMinutes());

        return ResponseEntity.ok(response);
    }

    public ResponseEntity<?> saveSessionAsPlan(Long sessionId, Long userId) {
        StudySession session = studySessionRepository.findById(sessionId).orElse(null);
        if (session == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Session not found");
        }

        if (!session.getUser().getUserId().equals(userId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Not your session");
        }

        StudyPlan plan = StudyPlan.builder()
                .user(session.getUser())
                .title(session.getTitle())
                .totalMinutes(session.getTotalMinutes())
                .createdAt(LocalDateTime.now())
                .build();

        StudyPlan savedPlan = studyPlanRepository.save(plan);

        List<SessionActivity> sessionActivities =
                sessionActivityRepository.findByStudySession_SessionIdOrderByActivityOrderAsc(sessionId);

        for (SessionActivity sessionActivity : sessionActivities) {
            PlanActivity planActivity = PlanActivity.builder()
                    .studyPlan(savedPlan)
                    .activityName(sessionActivity.getActivityName())
                    .durationMinutes(sessionActivity.getDurationMinutes())
                    .activityOrder(sessionActivity.getActivityOrder())
                    .note(sessionActivity.getNote())
                    .build();

            planActivityRepository.save(planActivity);
        }

        return ResponseEntity.ok(toResponse(savedPlan));
    }
}