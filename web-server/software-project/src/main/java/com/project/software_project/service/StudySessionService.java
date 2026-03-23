package com.project.software_project.service;

import java.util.Arrays;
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

    private String subjectsToString(List<String> subjects) {
        if (subjects == null || subjects.isEmpty()) return null;
        return String.join(",", subjects);
    }

    private List<String> stringToSubjects(String subjects) {
        if (subjects == null || subjects.isBlank()) return List.of();
        return Arrays.stream(subjects.split(","))
                     .map(String::trim)
                     .filter(s -> !s.isEmpty())
                     .collect(Collectors.toList());
    }

    private StudySessionDto.Response toResponse(StudySession session) {
        StudySessionDto.Response resp = new StudySessionDto.Response();
        resp.setId(session.getId());
        resp.setUserId(session.getUser().getUser_id());
        resp.setName(session.getName());
        resp.setCourseCode(session.getCourseCode());
        resp.setNotes(session.getNotes());
        resp.setSessionDate(session.getSessionDate());
        resp.setStartTime(session.getStartTime());
        resp.setEndTime(session.getEndTime());
        resp.setDurationMinutes(session.getDurationMinutes());
        resp.setFocusMinutes(session.getFocusMinutes());
        resp.setBreakMinutes(session.getBreakMinutes());
        resp.setSubjects(stringToSubjects(session.getSubjects()));
        resp.setIsTemplate(session.getIsTemplate());
        resp.setTemplateSourceId(session.getTemplateSourceId());
        return resp;
    }

    public ResponseEntity<?> createSession(StudySessionDto.CreateRequest request) {
        if (request.getUserId() == null ||
            request.getName() == null ||
            request.getName().isBlank() ||
            request.getCourseCode() == null ||
            request.getCourseCode().isBlank() ||
            request.getSessionDate() == null ||
            request.getStartTime() == null ||
            request.getEndTime() == null ||
            request.getFocusMinutes() == null ||
            request.getBreakMinutes() == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Missing required fields");
        }

        User user = userRepository.findById(request.getUserId()).orElse(null);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("User not found");
        }

        StudySession session = StudySession.builder()
                .user(user)
                .name(request.getName())
                .courseCode(request.getCourseCode())
                .notes(request.getNotes())
                .sessionDate(request.getSessionDate())
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .durationMinutes(request.getDurationMinutes())
                .focusMinutes(request.getFocusMinutes())
                .breakMinutes(request.getBreakMinutes())
                .subjects(subjectsToString(request.getSubjects()))
                .isTemplate(false)
                .templateSourceId(request.getTemplateSourceId())
                .build();

        StudySession saved = studySessionRepository.save(session);
        StudySessionDto.Response resp = toResponse(saved);

        if (Boolean.TRUE.equals(request.getSaveAsTemplate())) {
            StudySession template = StudySession.builder()
                    .user(user)
                    .name(request.getName())
                    .courseCode(request.getCourseCode())
                    .notes(request.getNotes())
                    .sessionDate(null)
                    .startTime(null)
                    .endTime(null)
                    .durationMinutes(request.getDurationMinutes())
                    .focusMinutes(request.getFocusMinutes())
                    .breakMinutes(request.getBreakMinutes())
                    .subjects(subjectsToString(request.getSubjects()))
                    .isTemplate(true)
                    .templateSourceId(saved.getId())
                    .build();
            studySessionRepository.save(template);
        }

        return ResponseEntity.ok(resp);
    }

    public ResponseEntity<?> updateSession(StudySessionDto.UpdateRequest request) {
        if (request.getSessionId() == null || request.getUserId() == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Missing required fields");
        }

        StudySession session = studySessionRepository.findById(request.getSessionId()).orElse(null);
        if (session == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Session not found");
        }

        if (!session.getUser().getUser_id().equals(request.getUserId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Not your session");
        }

        session.setName(request.getName());
        session.setCourseCode(request.getCourseCode());
        session.setNotes(request.getNotes());
        session.setSessionDate(request.getSessionDate());
        session.setStartTime(request.getStartTime());
        session.setEndTime(request.getEndTime());
        session.setDurationMinutes(request.getDurationMinutes());
        session.setFocusMinutes(request.getFocusMinutes());
        session.setBreakMinutes(request.getBreakMinutes());
        session.setSubjects(subjectsToString(request.getSubjects()));

        StudySession saved = studySessionRepository.save(session);
        return ResponseEntity.ok(toResponse(saved));
    }

    public ResponseEntity<?> deleteSession(Long sessionId, Long userId) {
        StudySession session = studySessionRepository.findById(sessionId).orElse(null);
        if (session == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Session not found");
        }

        if (!session.getUser().getUser_id().equals(userId)) {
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

        List<StudySessionDto.Response> sessions = studySessionRepository.findByUser(user)
                .stream()
                .filter(s -> !Boolean.TRUE.equals(s.getIsTemplate()))
                .map(this::toResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(sessions);
    }

    public ResponseEntity<List<StudySessionDto.Response>> listTemplatesForUser(Long userId) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return new ResponseEntity<>(List.of(), HttpStatus.OK);
        }

        List<StudySessionDto.Response> templates = studySessionRepository
                .findByUserAndIsTemplate(user, true)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(templates);
    }

    public ResponseEntity<?> createFromTemplate(StudySessionDto.CreateFromTemplateRequest request) {
        if (request.getTemplateId() == null || request.getUserId() == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Missing required fields");
        }

        User user = userRepository.findById(request.getUserId()).orElse(null);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("User not found");
        }

        StudySession template = studySessionRepository.findById(request.getTemplateId()).orElse(null);
        if (template == null || !Boolean.TRUE.equals(template.getIsTemplate())) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Template not found");
        }

        if (!template.getUser().getUser_id().equals(request.getUserId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Not your template");
        }

        StudySession newSession = StudySession.builder()
                .user(user)
                .name(template.getName())
                .courseCode(template.getCourseCode())
                .notes(template.getNotes())
                .sessionDate(request.getSessionDate())
                .startTime(request.getStartTime())
                .endTime(null)
                .durationMinutes(template.getDurationMinutes())
                .focusMinutes(template.getFocusMinutes())
                .breakMinutes(template.getBreakMinutes())
                .subjects(template.getSubjects())
                .isTemplate(false)
                .templateSourceId(template.getId())
                .build();

        StudySession saved = studySessionRepository.save(newSession);
        return ResponseEntity.ok(toResponse(saved));
    }

    public ResponseEntity<?> saveAsTemplate(StudySessionDto.TemplateCreateRequest request) {
        if (request.getSessionId() == null || request.getUserId() == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Missing required fields");
        }

        StudySession session = studySessionRepository.findById(request.getSessionId()).orElse(null);
        if (session == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Session not found");
        }

        if (!session.getUser().getUser_id().equals(request.getUserId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Not your session");
        }

        StudySession template = StudySession.builder()
                .user(session.getUser())
                .name(request.getTemplateName() != null ? request.getTemplateName() : session.getName())
                .courseCode(session.getCourseCode())
                .notes(session.getNotes())
                .sessionDate(null)
                .startTime(null)
                .endTime(null)
                .durationMinutes(session.getDurationMinutes())
                .focusMinutes(session.getFocusMinutes())
                .breakMinutes(session.getBreakMinutes())
                .subjects(session.getSubjects())
                .isTemplate(true)
                .templateSourceId(session.getId())
                .build();

        StudySession savedTemplate = studySessionRepository.save(template);
        return ResponseEntity.ok(toResponse(savedTemplate));
    }
}