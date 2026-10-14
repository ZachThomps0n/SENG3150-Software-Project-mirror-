package com.project.software_project.service;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;

import java.util.List;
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

    private SessionActivity existingActivity() {
        StudySession session = StudySession.builder().sessionId(1L).build();
        return SessionActivity.builder()
                .sessionActivityId(50L)
                .studySession(session)
                .activityName("Old name")
                .durationMinutes(20)
                .activityOrder(2)
                .note("Old note")
                .isCompleted(false)
                .build();
    }

    private SessionActivityDto.UpdateRequest updateRequest() {
        SessionActivityDto.UpdateRequest request = new SessionActivityDto.UpdateRequest();
        request.setSessionActivityId(50L);
        return request;
    }

    @Test
    void validRequest_updateAllFields_updatesAndSaved() {
        SessionActivity existing = existingActivity();
        SessionActivityDto.UpdateRequest request = updateRequest();
        request.setActivityName("Updated Activity Name");
        request.setNote("Updated Note");
        request.setIsCompleted(true);
        request.setDurationMinutes(50);
        request.setActivityOrder(3);

        when(sessionActivityRepository.findById(50L)).thenReturn(Optional.of(existing));
        when(sessionActivityRepository.save(any(SessionActivity.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        ResponseEntity<?> response = sessionActivityService.updateActivity(request);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        SessionActivityDto.Response body = assertInstanceOf(SessionActivityDto.Response.class, response.getBody());
        assertEquals(50L, body.getSessionActivityId());
        assertEquals(1L, body.getSessionId());
        assertEquals("Updated Activity Name", body.getActivityName());
        assertEquals(50, body.getDurationMinutes());
        assertEquals(3, body.getActivityOrder());
        assertEquals("Updated Note", body.getNote());
        assertTrue(body.getIsCompleted());
        verify(sessionActivityRepository).save(existing);
    }

    @Test
    void validRequest_updateActivityName_saved() {
        SessionActivity existing = existingActivity();
        SessionActivityDto.UpdateRequest request = updateRequest();
        request.setActivityName("New name");

        when(sessionActivityRepository.findById(50L)).thenReturn(Optional.of(existing));
        when(sessionActivityRepository.save(any(SessionActivity.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        ResponseEntity<?> response = sessionActivityService.updateActivity(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        SessionActivityDto.Response body = assertInstanceOf(SessionActivityDto.Response.class, response.getBody());
        assertEquals("New name", existing.getActivityName());
        assertEquals(20, existing.getDurationMinutes());
        assertEquals(2, existing.getActivityOrder());
        assertEquals("Old note", existing.getNote());
        assertFalse(existing.getIsCompleted());
    }

    @Test
    void updateActivity_noActivityFound_badRequest() {
        SessionActivityDto.UpdateRequest request = updateRequest();
        request.setSessionActivityId(2L);

        when(sessionActivityRepository.findById(2L)).thenReturn(Optional.empty());

        ResponseEntity<?> response = sessionActivityService.updateActivity(request);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Session activity not found", response.getBody());
        verify(sessionActivityRepository, never()).save(any());
    }

    @Test
    void invalidRequest_noActivityId_badRequest() {
        SessionActivityDto.UpdateRequest request = updateRequest();
        request.setSessionActivityId(null);

        ResponseEntity<?> response = sessionActivityService.updateActivity(request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Session activity ID is required", response.getBody());
    }

    @Test
    void invalidRequest_negativeDuration_badRequest() {
        SessionActivity existing = existingActivity();
        SessionActivityDto.UpdateRequest request = updateRequest();
        request.setDurationMinutes(-1);

        when(sessionActivityRepository.findById(50L)).thenReturn(Optional.of(existing));

        ResponseEntity<?> response = sessionActivityService.updateActivity(request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Duration must be greater than 0", response.getBody());
    }

    @Test
    void invalidRequest_negativeActivityOrder_badRequest() {
        SessionActivity existing = existingActivity();
        SessionActivityDto.UpdateRequest request = updateRequest();
        request.setActivityOrder(-1);

        when(sessionActivityRepository.findById(50L)).thenReturn(Optional.of(existing));

        ResponseEntity<?> response = sessionActivityService.updateActivity(request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Activity order must be greater than 0", response.getBody());
    }

    @Test
    void validRequest_deleteActivity_removedFromPersistance() {
        SessionActivity existing = existingActivity();

        when(sessionActivityRepository.findById(50L)).thenReturn(Optional.of(existing));

        ResponseEntity<?> response = sessionActivityService.deleteActivity(50L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Session activity deleted", response.getBody());
        verify(sessionActivityRepository).delete(existing);
    }

    @Test
    void invalidRequest_deleteActivity_activityNotFound() {
        when(sessionActivityRepository.findById(50L)).thenReturn(Optional.empty());

        ResponseEntity<?> response = sessionActivityService.deleteActivity(50L);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Session activity not found", response.getBody());
        verify(sessionActivityRepository, never()).delete(any());
    }

    @Test
    void markActivityComplete_existing_setsCompletedAndSaves() {
        SessionActivity existing = existingActivity();
        when(sessionActivityRepository.findById(50L)).thenReturn(Optional.of(existing));
        when(sessionActivityRepository.save(any(SessionActivity.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        ResponseEntity<?> response = sessionActivityService.markActivityComplete(50L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        SessionActivityDto.Response body = assertInstanceOf(SessionActivityDto.Response.class, response.getBody());
        assertTrue(body.getIsCompleted());
        assertTrue(existing.getIsCompleted());
        verify(sessionActivityRepository).save(existing);
        verify(sessionActivityRepository, never()).delete(any());
    }

    @Test
    void markActivityComplete_notFound_returnsNotFound() {
        when(sessionActivityRepository.findById(50L)).thenReturn(Optional.empty());

        ResponseEntity<?> response = sessionActivityService.markActivityComplete(50L);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Session activity not found", response.getBody());
        verify(sessionActivityRepository, never()).save(any());
    }

    @Test
    void markActivityIncomplete_existing_setsIncompleteAndSaves() {
        SessionActivity existing = existingActivity();
        existing.setIsCompleted(true);
        when(sessionActivityRepository.findById(50L)).thenReturn(Optional.of(existing));
        when(sessionActivityRepository.save(any(SessionActivity.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        ResponseEntity<?> response = sessionActivityService.markActivityIncomplete(50L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        SessionActivityDto.Response body = assertInstanceOf(SessionActivityDto.Response.class, response.getBody());
        assertFalse(body.getIsCompleted());
        assertFalse(existing.getIsCompleted());
        verify(sessionActivityRepository).save(existing);
    }

    @Test
    void markActivityIncomplete_notFound_returnsNotFound() {
        when(sessionActivityRepository.findById(50L)).thenReturn(Optional.empty());

        ResponseEntity<?> response = sessionActivityService.markActivityIncomplete(50L);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Session activity not found", response.getBody());
        verify(sessionActivityRepository, never()).save(any());
    }

    private SessionActivity activityWithOrder(long id, StudySession session, String name, int order) {
        return SessionActivity.builder()
                .sessionActivityId(id)
                .studySession(session)
                .activityName(name)
                .durationMinutes(10)
                .activityOrder(order)
                .isCompleted(false)
                .build();
    }

    @Test
    void listActivities_sessionExists_returnOrderByAsc() {
        StudySession session = StudySession.builder().sessionId(1L).build();
        SessionActivity firstActivity = activityWithOrder(1L, session, "Review Notes", 1);
        SessionActivity secondActivity = activityWithOrder(2L, session, "Practice Exam", 2);

        when(studySessionRepository.findById(1L)).thenReturn(Optional.of(session));
        when(sessionActivityRepository.findByStudySession_SessionIdOrderByActivityOrderAsc(1L))
                .thenReturn(List.of(firstActivity, secondActivity));

        ResponseEntity<List<SessionActivityDto.Response>> response = sessionActivityService
                .listActivitiesForSession(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        List<SessionActivityDto.Response> body = response.getBody();
        assertNotNull(body);
        assertEquals(2, body.size());

        assertEquals(1L, body.get(0).getSessionId());
        assertEquals(1L, body.get(0).getSessionActivityId());
        assertEquals("Review Notes", body.get(0).getActivityName());
        assertEquals(1, body.get(0).getActivityOrder());

        assertEquals(2L, body.get(1).getSessionActivityId());
        assertEquals("Practice Exam", body.get(1).getActivityName());
    }

    @Test
    void listActivities_sessionExistsWithNoActivities_returnsEmptyList() {
        StudySession session = StudySession.builder().sessionId(1L).build();

        when(studySessionRepository.findById(1L)).thenReturn(Optional.of(session));
        when(sessionActivityRepository.findByStudySession_SessionIdOrderByActivityOrderAsc(1L))
                .thenReturn(List.of());

        ResponseEntity<List<SessionActivityDto.Response>> response = sessionActivityService
                .listActivitiesForSession(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isEmpty());
    }

    @Test
    void listActivities_sessionDoesNotExist() {
        when(studySessionRepository.findById(1L)).thenReturn(Optional.empty());

        ResponseEntity<List<SessionActivityDto.Response>> response = sessionActivityService
                .listActivitiesForSession(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isEmpty());
        verifyNoInteractions(sessionActivityRepository);
    }

}
