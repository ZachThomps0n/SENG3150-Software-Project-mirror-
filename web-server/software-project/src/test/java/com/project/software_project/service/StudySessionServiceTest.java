package com.project.software_project.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;


import java.util.Optional;
import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.project.software_project.dtos.StudySessionDto;
import com.project.software_project.entities.Course;
import com.project.software_project.entities.StudySession;
import com.project.software_project.entities.User;
import com.project.software_project.repositories.CourseRepository;
import com.project.software_project.repositories.StudySessionRepository;
import com.project.software_project.repositories.UserRepository;

@ExtendWith(MockitoExtension.class)
class StudySessionServiceTest {

    @Mock
    private StudySessionRepository studySessionRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private CourseRepository courseRepository;

    private StudySessionService service;

    @BeforeEach
    void setUp() {
        service = new StudySessionService(
                studySessionRepository,
                userRepository,
                courseRepository
        );
    }

    private StudySessionDto.CreateRequest validRequest() {
        StudySessionDto.CreateRequest request = new StudySessionDto.CreateRequest();
        request.setUserId(1L);
        request.setCourseId(2L);
        request.setTitle("Algorithms Study");
        request.setTotalMinutes(30);
        return request;
    }

    @Test
    void createSession_validRequest_returnsCreatedSession() {
        StudySessionDto.CreateRequest request = validRequest();

        User user = mock(User.class);
        Course course = mock(Course.class);

        when(user.getUserId()).thenReturn(1L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(courseRepository.findById(2L)).thenReturn(Optional.of(course));

        when(studySessionRepository.save(any(StudySession.class)))
                .thenAnswer(invocation -> {
                    StudySession session = invocation.getArgument(0);
                    session.setSessionId(10L);
                    return session;
                });

        ResponseEntity<?> response = service.createSession(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());

        StudySessionDto.Response body = assertInstanceOf(
                StudySessionDto.Response.class,
                response.getBody()
        );

        assertEquals(10L, body.getSessionId());
        assertEquals("Algorithms Study", body.getTitle());
        assertEquals(30, body.getTotalMinutes());

        verify(studySessionRepository).save(any(StudySession.class));
    }

    @Test
    void createSession_nullUserId_returnsBadRequest() {
        StudySessionDto.CreateRequest request = validRequest();
        request.setUserId(null);

        ResponseEntity<?> response = service.createSession(request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Missing required fields", response.getBody());
        verifyNoInteractions(userRepository, courseRepository, studySessionRepository);
    }

    @Test
    void createSession_nullTitle_returnsBadRequest() {
        StudySessionDto.CreateRequest request = validRequest();
        request.setTitle(null);

        ResponseEntity<?> response = service.createSession(request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Missing required fields", response.getBody());
        verifyNoInteractions(userRepository, courseRepository, studySessionRepository);
    }

    @Test
    void createSession_blankTitle_returnsBadRequest() {
        StudySessionDto.CreateRequest request = validRequest();
        request.setTitle("");

        ResponseEntity<?> response = service.createSession(request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Missing required fields", response.getBody());
        verifyNoInteractions(userRepository, courseRepository, studySessionRepository);
    }

    @Test
    void createSession_nullTotalMinutes_returnsBadRequest() {
        StudySessionDto.CreateRequest request = validRequest();
        request.setTotalMinutes(null);

        ResponseEntity<?> response = service.createSession(request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Missing required fields", response.getBody());
        verifyNoInteractions(userRepository, courseRepository, studySessionRepository);
    }

    @Test
    void createSession_userNotFound_returnsBadRequest() {
        StudySessionDto.CreateRequest request = validRequest();

        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        ResponseEntity<?> response = service.createSession(request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("User not found", response.getBody());
        verifyNoInteractions(courseRepository, studySessionRepository);
    }

    @Test
    void createSession_courseNotFound_returnsBadRequest() {
        StudySessionDto.CreateRequest request = validRequest();
        User user = mock(User.class);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(courseRepository.findById(2L)).thenReturn(Optional.empty());

        ResponseEntity<?> response = service.createSession(request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Course not found", response.getBody());
        verify(studySessionRepository, never()).save(any(StudySession.class));
    }

    @Test
    void blankStatus_defaultsToActive() {
        StudySessionDto.CreateRequest request = validRequest();
        request.setStatus(" ");

        User user = mock(User.class);
        Course course = mock(Course.class);

        when(user.getUserId()).thenReturn(1L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(courseRepository.findById(2L)).thenReturn(Optional.of(course));

        when(studySessionRepository.save(any(StudySession.class)))
                .thenAnswer(invocation -> {
                    StudySession session = invocation.getArgument(0);
                    session.setSessionId(10L);
                    return session;
                });

        ResponseEntity<?> response = service.createSession(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());

        StudySessionDto.Response body =
                (StudySessionDto.Response) response.getBody();

        assertEquals("ACTIVE", body.getStatus());
    }

    @Test
    void providedStatusAndDates_arePreserved() {
        StudySessionDto.CreateRequest request = validRequest();

        LocalDateTime startedAt =
                LocalDateTime.of(2026, 10, 7, 9, 0);

        LocalDateTime completedAt =
                LocalDateTime.of(2026, 10, 7, 9, 30);

        request.setStatus("PAUSED");
        request.setStartedAt(startedAt);
        request.setCompletedAt(completedAt);

        User user = mock(User.class);
        Course course = mock(Course.class);

        when(user.getUserId()).thenReturn(1L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(courseRepository.findById(2L)).thenReturn(Optional.of(course));

        when(studySessionRepository.save(any(StudySession.class)))
                .thenAnswer(invocation -> {
                    StudySession session = invocation.getArgument(0);
                    session.setSessionId(10L);
                    return session;
                });

        ResponseEntity<?> response = service.createSession(request);

        StudySessionDto.Response body =
                (StudySessionDto.Response) response.getBody();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("PAUSED", body.getStatus());
        assertEquals(startedAt, body.getStartedAt());
        assertEquals(completedAt, body.getCompletedAt());
    }

    @Test
    void completedStatus_withoutCompletedAt_setsCompletionTime() {
        StudySessionDto.CreateRequest request = validRequest();
        request.setStatus("COMPLETED");
        request.setCompletedAt(null);

        User user = mock(User.class);
        Course course = mock(Course.class);

        when(user.getUserId()).thenReturn(1L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(courseRepository.findById(2L)).thenReturn(Optional.of(course));

        when(studySessionRepository.save(any(StudySession.class)))
                .thenAnswer(invocation -> {
                    StudySession session = invocation.getArgument(0);
                    session.setSessionId(10L);
                    return session;
                });

        ResponseEntity<?> response = service.createSession(request);

        StudySessionDto.Response body =
                (StudySessionDto.Response) response.getBody();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("COMPLETED", body.getStatus());
        assertNotNull(body.getCompletedAt());
    }
}