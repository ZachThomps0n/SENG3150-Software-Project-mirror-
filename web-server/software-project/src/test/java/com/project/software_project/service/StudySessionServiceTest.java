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

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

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
        StudySessionDto.CreateRequest request =
                new StudySessionDto.CreateRequest();

        request.setUserId(1L);
        request.setCourseId(2L);
        request.setTitle("Algorithms Study");
        request.setTotalMinutes(30);

        return request;
    }

    @Test
    void createSession_validRequest_returnsCreatedSession() {
        // Tests that valid session data creates and returns a study session.

        StudySessionDto.CreateRequest request = validRequest();

        User user = mock(User.class);
        Course course = mock(Course.class);

        when(user.getUserId()).thenReturn(1L);
        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        when(courseRepository.findById(2L))
                .thenReturn(Optional.of(course));

        when(studySessionRepository.save(any(StudySession.class)))
                .thenAnswer(invocation -> {
                    StudySession session =
                            invocation.getArgument(0);

                    session.setSessionId(10L);
                    return session;
                });

        ResponseEntity<?> response =
                service.createSession(request);

        assertEquals(
                HttpStatus.OK,
                response.getStatusCode()
        );

        StudySessionDto.Response body =
                assertInstanceOf(
                        StudySessionDto.Response.class,
                        response.getBody()
                );

        assertEquals(10L, body.getSessionId());
        assertEquals(
                "Algorithms Study",
                body.getTitle()
        );
        assertEquals(
                30,
                body.getTotalMinutes()
        );

        verify(studySessionRepository)
                .save(any(StudySession.class));
    }

    @Test
    void createSession_nullUserId_returnsBadRequest() {
        // Tests that a missing user ID is rejected before repositories are called.

        StudySessionDto.CreateRequest request =
                validRequest();

        request.setUserId(null);

        ResponseEntity<?> response =
                service.createSession(request);

        assertEquals(
                HttpStatus.BAD_REQUEST,
                response.getStatusCode()
        );

        assertEquals(
                "Missing required fields",
                response.getBody()
        );

        verifyNoInteractions(
                userRepository,
                courseRepository,
                studySessionRepository
        );
    }

    @Test
    void createSession_nullTitle_returnsBadRequest() {
        // Tests that a missing title is rejected as invalid input.

        StudySessionDto.CreateRequest request =
                validRequest();

        request.setTitle(null);

        ResponseEntity<?> response =
                service.createSession(request);

        assertEquals(
                HttpStatus.BAD_REQUEST,
                response.getStatusCode()
        );

        assertEquals(
                "Missing required fields",
                response.getBody()
        );

        verifyNoInteractions(
                userRepository,
                courseRepository,
                studySessionRepository
        );
    }

    @Test
    void createSession_blankTitle_returnsBadRequest() {
        // Tests that an empty title cannot be used to create a session.

        StudySessionDto.CreateRequest request =
                validRequest();

        request.setTitle("");

        ResponseEntity<?> response =
                service.createSession(request);

        assertEquals(
                HttpStatus.BAD_REQUEST,
                response.getStatusCode()
        );

        assertEquals(
                "Missing required fields",
                response.getBody()
        );

        verifyNoInteractions(
                userRepository,
                courseRepository,
                studySessionRepository
        );
    }

    @Test
    void createSession_nullTotalMinutes_returnsBadRequest() {
        // Tests that a session must contain a total duration.

        StudySessionDto.CreateRequest request =
                validRequest();

        request.setTotalMinutes(null);

        ResponseEntity<?> response =
                service.createSession(request);

        assertEquals(
                HttpStatus.BAD_REQUEST,
                response.getStatusCode()
        );

        assertEquals(
                "Missing required fields",
                response.getBody()
        );

        verifyNoInteractions(
                userRepository,
                courseRepository,
                studySessionRepository
        );
    }

    @Test
    void createSession_userNotFound_returnsBadRequest() {
        // Tests that session creation fails cleanly when the user does not exist.

        StudySessionDto.CreateRequest request =
                validRequest();

        when(userRepository.findById(1L))
                .thenReturn(Optional.empty());

        ResponseEntity<?> response =
                service.createSession(request);

        assertEquals(
                HttpStatus.BAD_REQUEST,
                response.getStatusCode()
        );

        assertEquals(
                "User not found",
                response.getBody()
        );

        verifyNoInteractions(
                courseRepository,
                studySessionRepository
        );
    }

    @Test
    void createSession_courseNotFound_returnsBadRequest() {
        // Tests that session creation fails when the selected course does not exist.

        StudySessionDto.CreateRequest request =
                validRequest();

        User user = mock(User.class);

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        when(courseRepository.findById(2L))
                .thenReturn(Optional.empty());

        ResponseEntity<?> response =
                service.createSession(request);

        assertEquals(
                HttpStatus.BAD_REQUEST,
                response.getStatusCode()
        );

        assertEquals(
                "Course not found",
                response.getBody()
        );

        verify(
                studySessionRepository,
                never()
        ).save(any(StudySession.class));
    }

    @Test
    void blankStatus_defaultsToActive() {
        // Tests that a blank status defaults to ACTIVE.

        StudySessionDto.CreateRequest request =
                validRequest();

        request.setStatus(" ");

        User user = mock(User.class);
        Course course = mock(Course.class);

        when(user.getUserId())
                .thenReturn(1L);

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        when(courseRepository.findById(2L))
                .thenReturn(Optional.of(course));

        when(studySessionRepository.save(any(StudySession.class)))
                .thenAnswer(invocation -> {
                    StudySession session =
                            invocation.getArgument(0);

                    session.setSessionId(10L);
                    return session;
                });

        ResponseEntity<?> response =
                service.createSession(request);

        assertEquals(
                HttpStatus.OK,
                response.getStatusCode()
        );

        StudySessionDto.Response body =
                (StudySessionDto.Response)
                        response.getBody();

        assertEquals(
                "ACTIVE",
                body.getStatus()
        );
    }

    @Test
    void providedStatusAndDates_arePreserved() {
        // Tests that supplied status and date values are kept during creation.

        StudySessionDto.CreateRequest request =
                validRequest();

        LocalDateTime startedAt =
                LocalDateTime.of(
                        2026,
                        10,
                        7,
                        9,
                        0
                );

        LocalDateTime completedAt =
                LocalDateTime.of(
                        2026,
                        10,
                        7,
                        9,
                        30
                );

        request.setStatus("PAUSED");
        request.setStartedAt(startedAt);
        request.setCompletedAt(completedAt);

        User user = mock(User.class);
        Course course = mock(Course.class);

        when(user.getUserId())
                .thenReturn(1L);

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        when(courseRepository.findById(2L))
                .thenReturn(Optional.of(course));

        when(studySessionRepository.save(any(StudySession.class)))
                .thenAnswer(invocation -> {
                    StudySession session =
                            invocation.getArgument(0);

                    session.setSessionId(10L);
                    return session;
                });

        ResponseEntity<?> response =
                service.createSession(request);

        StudySessionDto.Response body =
                (StudySessionDto.Response)
                        response.getBody();

        assertEquals(
                HttpStatus.OK,
                response.getStatusCode()
        );

        assertEquals(
                "PAUSED",
                body.getStatus()
        );

        assertEquals(
                startedAt,
                body.getStartedAt()
        );

        assertEquals(
                completedAt,
                body.getCompletedAt()
        );
    }

    @Test
    void completedStatus_withoutCompletedAt_setsCompletionTime() {
        // Tests that a completed session automatically receives a completion time.

        StudySessionDto.CreateRequest request =
                validRequest();

        request.setStatus("COMPLETED");
        request.setCompletedAt(null);

        User user = mock(User.class);
        Course course = mock(Course.class);

        when(user.getUserId())
                .thenReturn(1L);

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        when(courseRepository.findById(2L))
                .thenReturn(Optional.of(course));

        when(studySessionRepository.save(any(StudySession.class)))
                .thenAnswer(invocation -> {
                    StudySession session =
                            invocation.getArgument(0);

                    session.setSessionId(10L);
                    return session;
                });

        ResponseEntity<?> response =
                service.createSession(request);

        StudySessionDto.Response body =
                (StudySessionDto.Response)
                        response.getBody();

        assertEquals(
                HttpStatus.OK,
                response.getStatusCode()
        );

        assertEquals(
                "COMPLETED",
                body.getStatus()
        );

        assertNotNull(
                body.getCompletedAt()
        );
    }

    @Test
    void updateSession_validRequest_updatesSession() {
        // Tests that valid update values are applied to an existing session.

        User user = mock(User.class);

        when(user.getUserId())
                .thenReturn(1L);

        StudySession session =
                StudySession.builder()
                        .sessionId(10L)
                        .user(user)
                        .title("Old Title")
                        .status("ACTIVE")
                        .startedAt(
                                LocalDateTime.of(
                                        2026,
                                        10,
                                        7,
                                        9,
                                        0
                                )
                        )
                        .totalMinutes(30)
                        .build();

        LocalDateTime updatedStart =
                LocalDateTime.of(
                        2026,
                        10,
                        8,
                        10,
                        0
                );

        LocalDateTime completedAt =
                LocalDateTime.of(
                        2026,
                        10,
                        8,
                        11,
                        0
                );

        StudySessionDto.UpdateRequest request =
                new StudySessionDto.UpdateRequest();

        request.setSessionId(10L);
        request.setUserId(1L);
        request.setTitle("Updated Algorithms Study");
        request.setStatus("COMPLETED");
        request.setStartedAt(updatedStart);
        request.setCompletedAt(completedAt);
        request.setTotalMinutes(60);

        when(studySessionRepository.findById(10L))
                .thenReturn(Optional.of(session));

        when(studySessionRepository.save(any(StudySession.class)))
                .thenAnswer(invocation ->
                        invocation.getArgument(0)
                );

        ResponseEntity<?> response =
                service.updateSession(request);

        assertEquals(
                HttpStatus.OK,
                response.getStatusCode()
        );

        StudySessionDto.Response body =
                assertInstanceOf(
                        StudySessionDto.Response.class,
                        response.getBody()
                );

        assertEquals(
                "Updated Algorithms Study",
                body.getTitle()
        );

        assertEquals(
                "COMPLETED",
                body.getStatus()
        );

        assertEquals(
                updatedStart,
                body.getStartedAt()
        );

        assertEquals(
                completedAt,
                body.getCompletedAt()
        );

        assertEquals(
                60,
                body.getTotalMinutes()
        );

        verify(studySessionRepository)
                .save(session);
    }

    @Test
    void updateSession_nonExistentSession_returnsNotFound() {
        // Tests that updating an unknown session returns 404 instead of crashing.

        StudySessionDto.UpdateRequest request =
                new StudySessionDto.UpdateRequest();

        request.setSessionId(999L);
        request.setUserId(1L);

        when(studySessionRepository.findById(999L))
                .thenReturn(Optional.empty());

        ResponseEntity<?> response =
                service.updateSession(request);

        assertEquals(
                HttpStatus.NOT_FOUND,
                response.getStatusCode()
        );

        assertEquals(
                "Session not found",
                response.getBody()
        );

        verify(
                studySessionRepository,
                never()
        ).save(any(StudySession.class));
    }

    @Test
    void updateSession_wrongUser_returnsForbidden() {
        // Tests that a user cannot update another user's session.

        User owner = mock(User.class);

        when(owner.getUserId())
                .thenReturn(1L);

        StudySession session =
                StudySession.builder()
                        .sessionId(10L)
                        .user(owner)
                        .title("Algorithms Study")
                        .status("ACTIVE")
                        .totalMinutes(30)
                        .build();

        StudySessionDto.UpdateRequest request =
                new StudySessionDto.UpdateRequest();

        request.setSessionId(10L);
        request.setUserId(999L);

        when(studySessionRepository.findById(10L))
                .thenReturn(Optional.of(session));

        ResponseEntity<?> response =
                service.updateSession(request);

        assertEquals(
                HttpStatus.FORBIDDEN,
                response.getStatusCode()
        );

        assertEquals(
                "Not your session",
                response.getBody()
        );

        verify(
                studySessionRepository,
                never()
        ).save(any(StudySession.class));
    }

    @Test
    void completeSession_validSession_marksCompleted() {
        // Tests that completing a session changes its status and records completion time.

        User user = mock(User.class);

        when(user.getUserId())
                .thenReturn(1L);

        StudySession session =
                StudySession.builder()
                        .sessionId(10L)
                        .user(user)
                        .title("Algorithms Study")
                        .status("ACTIVE")
                        .totalMinutes(30)
                        .build();

        when(studySessionRepository.findById(10L))
                .thenReturn(Optional.of(session));

        when(studySessionRepository.save(any(StudySession.class)))
                .thenAnswer(invocation ->
                        invocation.getArgument(0)
                );

        ResponseEntity<?> response =
                service.completeSession(
                        10L,
                        1L
                );

        assertEquals(
                HttpStatus.OK,
                response.getStatusCode()
        );

        StudySessionDto.Response body =
                assertInstanceOf(
                        StudySessionDto.Response.class,
                        response.getBody()
                );

        assertEquals(
                "COMPLETED",
                body.getStatus()
        );

        assertNotNull(
                body.getCompletedAt()
        );

        verify(studySessionRepository)
                .save(session);
    }

    @Test
    void deleteSession_validSession_deletesSession() {
        // Tests that the owner can successfully delete their study session.

        User user = mock(User.class);

        when(user.getUserId())
                .thenReturn(1L);

        StudySession session =
                StudySession.builder()
                        .sessionId(10L)
                        .user(user)
                        .title("Algorithms Study")
                        .status("ACTIVE")
                        .totalMinutes(30)
                        .build();

        when(studySessionRepository.findById(10L))
                .thenReturn(Optional.of(session));

        ResponseEntity<?> response =
                service.deleteSession(
                        10L,
                        1L
                );

        assertEquals(
                HttpStatus.OK,
                response.getStatusCode()
        );

        assertEquals(
                "Session deleted",
                response.getBody()
        );

        verify(studySessionRepository)
                .delete(session);
    }

    @Test
    void listSessionsForUser_validUser_returnsSessions() {
        // Tests that a valid user receives their saved study sessions.

        User user = mock(User.class);

        when(user.getUserId())
                .thenReturn(1L);

        StudySession session =
                StudySession.builder()
                        .sessionId(10L)
                        .user(user)
                        .title("Algorithms Study")
                        .status("ACTIVE")
                        .totalMinutes(30)
                        .build();

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        when(studySessionRepository
                .findByUserOrderByStartedAtDesc(user))
                .thenReturn(List.of(session));

        ResponseEntity<List<StudySessionDto.Response>>
                response =
                service.listSessionsForUser(1L);

        assertEquals(
                HttpStatus.OK,
                response.getStatusCode()
        );

        assertNotNull(
                response.getBody()
        );

        assertEquals(
                1,
                response.getBody().size()
        );

        assertEquals(
                10L,
                response.getBody()
                        .get(0)
                        .getSessionId()
        );

        assertEquals(
                "Algorithms Study",
                response.getBody()
                        .get(0)
                        .getTitle()
        );
    }

    @Test
    void getSessionById_validSession_returnsSession() {
        // Tests that the owner can retrieve the correct study session by ID.

        User user = mock(User.class);

        when(user.getUserId())
                .thenReturn(1L);

        StudySession session =
                StudySession.builder()
                        .sessionId(10L)
                        .planId(5L)
                        .user(user)
                        .title("Algorithms Study")
                        .status("ACTIVE")
                        .totalMinutes(30)
                        .build();

        when(studySessionRepository.findById(10L))
                .thenReturn(Optional.of(session));

        ResponseEntity<StudySessionDto.Response>
                response =
                service.getSessionById(
                        10L,
                        1L
                );

        assertEquals(
                HttpStatus.OK,
                response.getStatusCode()
        );

        assertNotNull(
                response.getBody()
        );

        assertEquals(
                10L,
                response.getBody()
                        .getSessionId()
        );

        assertEquals(
                5L,
                response.getBody()
                        .getPlanId()
        );

        assertEquals(
                "Algorithms Study",
                response.getBody()
                        .getTitle()
        );

        assertEquals(
                "ACTIVE",
                response.getBody()
                        .getStatus()
        );
    }

    @Test
    void completeSession_nonExistentSession_returnsNotFound() {
        // Tests that completing an unknown session returns 404.

        when(studySessionRepository.findById(999L))
                .thenReturn(Optional.empty());

        ResponseEntity<?> response =
                service.completeSession(999L, 1L);

        assertEquals(
                HttpStatus.NOT_FOUND,
                response.getStatusCode()
        );

        assertEquals(
                "Session not found",
                response.getBody()
        );
    }

    @Test
    void deleteSession_wrongUser_returnsForbidden() {
        // Tests that a user cannot delete another user's session.

        User owner = mock(User.class);

        when(owner.getUserId())
                .thenReturn(1L);

        StudySession session =
                StudySession.builder()
                        .sessionId(10L)
                        .user(owner)
                        .title("Algorithms Study")
                        .status("ACTIVE")
                        .totalMinutes(30)
                        .build();

        when(studySessionRepository.findById(10L))
                .thenReturn(Optional.of(session));

        ResponseEntity<?> response =
                service.deleteSession(10L, 999L);

        assertEquals(
                HttpStatus.FORBIDDEN,
                response.getStatusCode()
        );

        assertEquals(
                "Not your session",
                response.getBody()
        );

        verify(
                studySessionRepository,
                never()
        ).delete(any(StudySession.class));
    }

    @Test
    void getSessionById_nonExistentSession_returnsNotFound() {
        // Tests that retrieving an unknown session returns 404.

        when(studySessionRepository.findById(999L))
                .thenReturn(Optional.empty());

        ResponseEntity<StudySessionDto.Response> response =
                service.getSessionById(999L, 1L);

        assertEquals(
                HttpStatus.NOT_FOUND,
                response.getStatusCode()
        );
    }
}