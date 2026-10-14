package com.project.software_project.service;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.project.software_project.dtos.SessionActivityDto;
import com.project.software_project.entities.SessionActivity;
import com.project.software_project.entities.StudySession;
import com.project.software_project.repositories.SessionActivityRepository;
import com.project.software_project.repositories.StudySessionRepository;

@ExtendWith(MockitoExtension.class)
public class StudyActivityServiceTest {

    @Mock
    private SessionActivityRepository sessionActivityRepository;

    @Mock
    private StudySessionRepository studySessionRepository;

    @InjectMocks
    private SessionActivityService sessionActivityService;

    @Test
    void validRequest_createActivity_saved() {
        StudySession session = StudySession.builder().sessionId(1L).build();

        SessionActivityDto.CreateRequest request = new SessionActivityDto.CreateRequest();
        request.setSessionId(1L);
        request.setActivityName("Practice questions");
        request.setDurationMinutes(30);
        request.setActivityOrder(1);
        request.setNote("Chapter 3");

        when(studySessionRepository.findById(1L)).thenReturn(Optional.of(session));
        when(sessionActivityRepository.save(any(SessionActivity.class)))
                .thenAnswer(inv -> {
                    SessionActivity a = inv.getArgument(0);
                    a.setSessionActivityId(50L);
                    return a;
                });

        ResponseEntity<?> response = sessionActivityService.createActivity(request);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        SessionActivityDto.Response body = assertInstanceOf(SessionActivityDto.Response.class, response.getBody());
        assertEquals(50L, body.getSessionActivityId());
        assertEquals(1L, body.getSessionId());
        assertEquals("Practice questions", body.getActivityName());
        assertEquals(30, body.getDurationMinutes());
        assertEquals(1, body.getActivityOrder());
        assertEquals("Chapter 3", body.getNote());

        ArgumentCaptor<SessionActivity> saved = ArgumentCaptor.forClass(SessionActivity.class);
        verify(sessionActivityRepository).save(saved.capture());
        assertSame(session, saved.getValue().getStudySession());
        assertEquals("Practice questions", saved.getValue().getActivityName());
    }

    @Test
    void createActivity_missingSessionId() {
        SessionActivityDto.CreateRequest request = new SessionActivityDto.CreateRequest();
        request.setSessionId(null);
        request.setActivityName("Practice questions");
        request.setDurationMinutes(30);
        request.setActivityOrder(1);
        request.setNote("Chapter 3");

        ResponseEntity<?> response = sessionActivityService.createActivity(request);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Missing or invalid required fields", response.getBody());
    }

    @Test
    void createActivity_missingActivityName() {
        SessionActivityDto.CreateRequest request = new SessionActivityDto.CreateRequest();
        request.setSessionId(1L);
        request.setActivityName(null);
        request.setDurationMinutes(30);
        request.setActivityOrder(1);
        request.setNote("Chapter 3");

        ResponseEntity<?> response = sessionActivityService.createActivity(request);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Missing or invalid required fields", response.getBody());
    }

    @Test
    void createActivity_missingDurationMinutes() {
        SessionActivityDto.CreateRequest request = new SessionActivityDto.CreateRequest();
        request.setSessionId(1L);
        request.setActivityName("activity name");
        request.setDurationMinutes(null);
        request.setActivityOrder(1);
        request.setNote("Chapter 3");

        ResponseEntity<?> response = sessionActivityService.createActivity(request);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Missing or invalid required fields", response.getBody());
    }

    @Test
    void createActivity_negativeDurationMinutes() {
        SessionActivityDto.CreateRequest request = new SessionActivityDto.CreateRequest();
        request.setSessionId(1L);
        request.setActivityName("activity name");
        request.setDurationMinutes(-1);
        request.setActivityOrder(1);
        request.setNote("Chapter 3");

        ResponseEntity<?> response = sessionActivityService.createActivity(request);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Missing or invalid required fields", response.getBody());
    }

    @Test
    void createActivity_missingActivityOrder() {
        SessionActivityDto.CreateRequest request = new SessionActivityDto.CreateRequest();
        request.setSessionId(1L);
        request.setActivityName("activity name");
        request.setDurationMinutes(30);
        request.setActivityOrder(null);
        request.setNote("Chapter 3");

        ResponseEntity<?> response = sessionActivityService.createActivity(request);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Missing or invalid required fields", response.getBody());
    }

    @Test
    void createActivity_negativeActivityOrder() {
        SessionActivityDto.CreateRequest request = new SessionActivityDto.CreateRequest();
        request.setSessionId(1L);
        request.setActivityName("activity name");
        request.setDurationMinutes(30);
        request.setActivityOrder(-1);
        request.setNote("Chapter 3");

        ResponseEntity<?> response = sessionActivityService.createActivity(request);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Missing or invalid required fields", response.getBody());
    }

    @Test
    void createActivity_noStudySession() {

        SessionActivityDto.CreateRequest request = new SessionActivityDto.CreateRequest();
        request.setSessionId(1L);
        request.setActivityName("Practice questions");
        request.setDurationMinutes(30);
        request.setActivityOrder(1);
        request.setNote("Chapter 3");

        when(studySessionRepository.findById(1L)).thenReturn(Optional.empty());

        ResponseEntity<?> response = sessionActivityService.createActivity(request);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Study session not found", response.getBody());
    }

    // @Test
    // void validRequest_updateActivity_saved() {
    // SessionActivityDto.UpdateRequest request = new
    // SessionActivityDto.UpdateRequest();
    // request.se
    // }

}
