package com.project.software_project.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.project.software_project.dtos.StudySessionDto;
import com.project.software_project.entities.Course;
import com.project.software_project.entities.StudySession;
import com.project.software_project.entities.User;
import com.project.software_project.infrastructure.canvas.CanvasService;
import com.project.software_project.repositories.CourseRepository;
import com.project.software_project.repositories.StudySessionRepository;
import com.project.software_project.repositories.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class StudySessionService {

    private final StudySessionRepository studySessionRepository;
    private final UserRepository userRepository;
    private final CourseRepository courseRepository;

    private static final Logger log = LoggerFactory.getLogger(CanvasService.class);

    private StudySessionDto.Response toResponse(StudySession session) {
        StudySessionDto.Response response = new StudySessionDto.Response();
        response.setSessionId(session.getSessionId());
        response.setPlanId(session.getPlanId());
        response.setUserId(session.getUser().getUserId());
        response.setTitle(session.getTitle());
        response.setStatus(session.getStatus());
        response.setStartedAt(session.getStartedAt());
        response.setCompletedAt(session.getCompletedAt());
        response.setTotalMinutes(session.getTotalMinutes());
        return response;
    }

    public ResponseEntity<?> createSession(StudySessionDto.CreateRequest request) {
        if (request.getUserId() == null
                || request.getTitle() == null
                || request.getTitle().isBlank()
                || request.getTotalMinutes() == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Missing required fields");
        }

        User user = userRepository.findById(request.getUserId()).orElse(null);
        if (user == null) {
            log.info("[Create Session] - Failed to find user", request.getUserId());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("User not found");
        }

        Course course = courseRepository.findById(request.getCourseId()).orElse(null);
        if (course == null) {
            log.info("[Create Session] - Failed to find course", request.getCourseId());

            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Course not found");
        }

        String status = (request.getStatus() != null && !request.getStatus().isBlank())
                ? request.getStatus()
                : "ACTIVE";

        LocalDateTime startedAt = request.getStartedAt() != null
                ? request.getStartedAt()
                : LocalDateTime.now();

        LocalDateTime completedAt = request.getCompletedAt();

        if ("COMPLETED".equalsIgnoreCase(status) && completedAt == null) {
            completedAt = LocalDateTime.now();
        }

        StudySession session = StudySession.builder()
                .planId(request.getPlanId())
                .user(user)
                .course(course)
                .title(request.getTitle().trim())
                .status(status)
                .startedAt(startedAt)
                .completedAt(completedAt)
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

        if (request.getTitle() != null && !request.getTitle().isBlank()) {
            session.setTitle(request.getTitle().trim());
        }

        if (request.getStatus() != null && !request.getStatus().isBlank()) {
            session.setStatus(request.getStatus());
        }

        if (request.getStartedAt() != null) {
            session.setStartedAt(request.getStartedAt());
        }

        if (request.getTotalMinutes() != null) {
            session.setTotalMinutes(request.getTotalMinutes());
        }

        if (request.getCompletedAt() != null) {
            session.setCompletedAt(request.getCompletedAt());
        } else if ("COMPLETED".equalsIgnoreCase(session.getStatus()) && session.getCompletedAt() == null) {
            session.setCompletedAt(LocalDateTime.now());
        } else if (!"COMPLETED".equalsIgnoreCase(session.getStatus())) {
            session.setCompletedAt(null);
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
