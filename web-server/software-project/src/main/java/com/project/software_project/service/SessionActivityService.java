package com.project.software_project.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.project.software_project.dtos.SessionActivityDto;
import com.project.software_project.entities.SessionActivity;
import com.project.software_project.entities.StudySession;
import com.project.software_project.repositories.SessionActivityRepository;
import com.project.software_project.repositories.StudySessionRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SessionActivityService {

    private final SessionActivityRepository sessionActivityRepository;
    private final StudySessionRepository studySessionRepository;

    private SessionActivityDto.Response toResponse(SessionActivity activity) {
        SessionActivityDto.Response resp = new SessionActivityDto.Response();
        resp.setSessionActivityId(activity.getSessionActivityId());
        resp.setSessionId(activity.getStudySession().getSessionId());
        resp.setActivityName(activity.getActivityName());
        resp.setDurationMinutes(activity.getDurationMinutes());
        resp.setActivityOrder(activity.getActivityOrder());
        resp.setNote(activity.getNote());
        resp.setIsCompleted(activity.getIsCompleted());
        return resp;
    }

    public ResponseEntity<?> createActivity(SessionActivityDto.CreateRequest request) {
        if (request.getSessionId() == null ||
            request.getActivityName() == null ||
            request.getActivityName().isBlank() ||
            request.getDurationMinutes() == null ||
            request.getActivityOrder() == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Missing required fields");
        }

        StudySession session = studySessionRepository.findById(request.getSessionId()).orElse(null);
        if (session == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Study session not found");
        }

        SessionActivity activity = SessionActivity.builder()
                .studySession(session)
                .activityName(request.getActivityName())
                .durationMinutes(request.getDurationMinutes())
                .activityOrder(request.getActivityOrder())
                .note(request.getNote())
                .isCompleted(request.getIsCompleted() != null ? request.getIsCompleted() : false)
                .build();

        SessionActivity saved = sessionActivityRepository.save(activity);
        return ResponseEntity.ok(toResponse(saved));
    }

    public ResponseEntity<?> updateActivity(SessionActivityDto.UpdateRequest request) {
        if (request.getSessionActivityId() == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Session activity ID is required");
        }

        SessionActivity activity = sessionActivityRepository.findById(request.getSessionActivityId()).orElse(null);
        if (activity == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Session activity not found");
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

        if (request.getIsCompleted() != null) {
            activity.setIsCompleted(request.getIsCompleted());
        }

        SessionActivity saved = sessionActivityRepository.save(activity);
        return ResponseEntity.ok(toResponse(saved));
    }

    public ResponseEntity<?> deleteActivity(Long sessionActivityId) {
        SessionActivity activity = sessionActivityRepository.findById(sessionActivityId).orElse(null);
        if (activity == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Session activity not found");
        }

        sessionActivityRepository.delete(activity);
        return ResponseEntity.ok("Session activity deleted");
    }

    public ResponseEntity<List<SessionActivityDto.Response>> listActivitiesForSession(Long sessionId) {
        StudySession session = studySessionRepository.findById(sessionId).orElse(null);
        if (session == null) {
            return ResponseEntity.ok(List.of());
        }

        List<SessionActivityDto.Response> activities = sessionActivityRepository
                .findByStudySession_SessionIdOrderByActivityOrderAsc(sessionId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(activities);
    }

    public ResponseEntity<?> markActivityComplete(Long sessionActivityId) {
        SessionActivity activity = sessionActivityRepository.findById(sessionActivityId).orElse(null);
        if (activity == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Session activity not found");
        }

        activity.setIsCompleted(true);
        SessionActivity saved = sessionActivityRepository.save(activity);
        return ResponseEntity.ok(toResponse(saved));
    }

    public ResponseEntity<?> markActivityIncomplete(Long sessionActivityId) {
        SessionActivity activity = sessionActivityRepository.findById(sessionActivityId).orElse(null);
        if (activity == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Session activity not found");
        }

        activity.setIsCompleted(false);
        SessionActivity saved = sessionActivityRepository.save(activity);
        return ResponseEntity.ok(toResponse(saved));
    }
}