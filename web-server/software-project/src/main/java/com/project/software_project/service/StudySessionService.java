package com.project.software_project.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.project.software_project.dtos.StudySessionDto;
import com.project.software_project.entities.StudySession;
import com.project.software_project.entities.User;
import com.project.software_project.repositories.StudySessionRepository;
import com.project.software_project.repositories.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class StudySessionService {

    private final StudySessionRepository studySessionRepository;
    private final UserRepository userRepository;

    private StudySessionDto.Response toResponse(StudySession session) {
        StudySessionDto.Response resp = new StudySessionDto.Response();
        resp.setSessionId(session.getSessionId());
        resp.setPlanId(session.getPlanId());
        resp.setUserId(session.getUser().getUserId());
        resp.setTitle(session.getTitle());
        resp.setStatus(session.getStatus());
        resp.setStartedAt(session.getStartedAt());
        resp.setCompletedAt(session.getCompletedAt());
        resp.setTotalMinutes(session.getTotalMinutes());
        return resp;
    }

    public ResponseEntity<?> createSession(StudySessionDto.CreateRequest request) {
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

        StudySession session = StudySession.builder()
                .planId(request.getPlanId())
                .user(user)
                .title(request.getTitle())
                .status(request.getStatus() != null ? request.getStatus() : "ACTIVE")
                .startedAt(request.getStartedAt() != null ? request.getStartedAt() : LocalDateTime.now())
                .completedAt(request.getCompletedAt())
                .totalMinutes(request.getTotalMinutes())
                .build();

        StudySession saved = studySessionRepository.save(session);
        return ResponseEntity.ok(toResponse(saved));
    }

    public ResponseEntity<?> updateSession(StudySessionDto.UpdateRequest request) {
        if (request.getSessionId() == null || request.getUserId() == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Missing required fields");
        }

        StudySession session = studySessionRepository.findById(request.getSessionId()).orElse(null);
        if (session == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Session not found");
        }

        if (!session.getUser().getUserId().equals(request.getUserId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Not your session");
        }

        if (request.getTitle() != null) {
            session.setTitle(request.getTitle());
        }

        if (request.getStatus() != null) {
            session.setStatus(request.getStatus());
        }

        if (request.getStartedAt() != null) {
            session.setStartedAt(request.getStartedAt());
        }

        if (request.getCompletedAt() != null) {
            session.setCompletedAt(request.getCompletedAt());
        }

        if (request.getTotalMinutes() != null) {
            session.setTotalMinutes(request.getTotalMinutes());
        }

        StudySession saved = studySessionRepository.save(session);
        return ResponseEntity.ok(toResponse(saved));
    }

    public ResponseEntity<?> deleteSession(Long sessionId, Long userId) {
        StudySession session = studySessionRepository.findById(sessionId).orElse(null);
        if (session == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Session not found");
        }

        if (!session.getUser().getUserId().equals(userId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Not your session");
        }

        studySessionRepository.delete(session);
        return ResponseEntity.ok("Session deleted");
    }

    public ResponseEntity<List<StudySessionDto.Response>> listSessionsForUser(Long userId) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return new ResponseEntity<>(List.of(), HttpStatus.OK);
        }

        List<StudySessionDto.Response> sessions = studySessionRepository
                .findByUserOrderByStartedAtDesc(user)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(sessions);
    }

    public ResponseEntity<StudySessionDto.Response> getSessionById(Long sessionId, Long userId) {
        StudySession session = studySessionRepository.findById(sessionId).orElse(null);

        if (session == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        if (!session.getUser().getUserId().equals(userId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return ResponseEntity.ok(toResponse(session));
    }

    public ResponseEntity<?> completeSession(Long sessionId, Long userId) {
        StudySession session = studySessionRepository.findById(sessionId).orElse(null);

        if (session == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Session not found");
        }

        if (!session.getUser().getUserId().equals(userId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Not your session");
        }

        session.setStatus("COMPLETED");
        session.setCompletedAt(LocalDateTime.now());

        StudySession saved = studySessionRepository.save(session);
        return ResponseEntity.ok(toResponse(saved));
    }
}