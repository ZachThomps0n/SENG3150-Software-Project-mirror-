package com.project.software_project.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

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

@ExtendWith(MockitoExtension.class)
class StudyPlanServiceTest {

        @Mock
        private StudyPlanRepository studyPlanRepository;

        @Mock
        private PlanActivityRepository planActivityRepository;

        @Mock
        private StudySessionRepository studySessionRepository;

        @Mock
        private SessionActivityRepository sessionActivityRepository;

        @Mock
        private UserRepository userRepository;

        @InjectMocks
        private StudyPlanService studyPlanService;

        @Test
        void createPlan_withValidRequest_createsAndReturnsPlan() {
                // Tests that a valid request creates and returns a study plan.

                Long userId = 1L;

                User user = User.builder()
                                .userId(userId)
                                .provider("GOOGLE")
                                .googleSub("google-123")
                                .build();

                StudyPlanDto.CreateRequest request = new StudyPlanDto.CreateRequest();

                request.setUserId(userId);
                request.setTitle("Exam Study Plan");
                request.setGoal("Prepare for final exam");
                request.setTotalMinutes(120);

                when(userRepository.findById(userId))
                                .thenReturn(Optional.of(user));

                when(studyPlanRepository.save(any(StudyPlan.class)))
                                .thenAnswer(invocation -> {
                                        StudyPlan plan = invocation.getArgument(0);
                                        plan.setPlanId(10L);
                                        return plan;
                                });

                when(studySessionRepository
                                .countByPlanIdAndStatus(10L, "COMPLETED"))
                                .thenReturn(0L);

                ResponseEntity<?> response = studyPlanService.createPlan(request);

                assertEquals(
                                HttpStatus.OK,
                                response.getStatusCode());

                StudyPlanDto.Response body = assertInstanceOf(
                                StudyPlanDto.Response.class,
                                response.getBody());

                assertEquals(10L, body.getPlanId());
                assertEquals(userId, body.getUserId());
                assertEquals("Exam Study Plan", body.getTitle());
                assertEquals(120, body.getTotalMinutes());

                verify(studyPlanRepository)
                                .save(any(StudyPlan.class));
        }

        @Test
        void createPlan_withInvalidRequest_returns400() {
                StudyPlanDto.CreateRequest request = new StudyPlanDto.CreateRequest();

                request.setUserId(null);
                request.setTitle("Exam Study Plan");
                request.setGoal("Prepare for final exam");
                request.setTotalMinutes(120);

                ResponseEntity<?> response = studyPlanService.createPlan(request);

                assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
                assertEquals("Missing required fields", response.getBody());

        }

        @Test
        void createPlan_withInvalidRequest_userNotFound_returns400() {
                StudyPlanDto.CreateRequest request = new StudyPlanDto.CreateRequest();

                request.setUserId(1L);
                request.setTitle("Exam Study Plan");
                request.setGoal("Prepare for final exam");
                request.setTotalMinutes(120);

                when(userRepository.findById(
                                1L))
                                .thenReturn(Optional.empty());

                ResponseEntity<?> response = studyPlanService.createPlan(request);

                assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
                assertEquals("User not found", response.getBody());

        }

        @Test
        void startSessionFromPlan_validPlan_createsSessionWithActivities() {
                // Tests that a valid saved plan creates a session and copies its activities.

                Long userId = 1L;
                Long planId = 10L;

                User user = User.builder()
                                .userId(userId)
                                .provider("GOOGLE")
                                .googleSub("google-123")
                                .build();

                StudyPlan plan = StudyPlan.builder()
                                .planId(planId)
                                .user(user)
                                .title("Algorithms Plan")
                                .totalMinutes(60)
                                .build();

                PlanActivity firstActivity = PlanActivity.builder()
                                .activityName("Review lecture notes")
                                .durationMinutes(30)
                                .activityOrder(0)
                                .note("Week 4")
                                .build();

                PlanActivity secondActivity = PlanActivity.builder()
                                .activityName("Practice questions")
                                .durationMinutes(30)
                                .activityOrder(1)
                                .note("Tutorial set")
                                .build();

                when(studyPlanRepository.findById(planId))
                                .thenReturn(Optional.of(plan));

                when(planActivityRepository
                                .findByStudyPlan_PlanIdOrderByActivityOrderAsc(planId))
                                .thenReturn(List.of(
                                                firstActivity,
                                                secondActivity));

                when(studySessionRepository
                                .save(any(StudySession.class)))
                                .thenAnswer(invocation -> {
                                        StudySession session = invocation.getArgument(0);

                                        session.setSessionId(50L);
                                        return session;
                                });

                ResponseEntity<?> response = studyPlanService.startSessionFromPlan(
                                planId,
                                userId);

                assertEquals(
                                HttpStatus.OK,
                                response.getStatusCode());

                StudySessionDto.Response body = assertInstanceOf(
                                StudySessionDto.Response.class,
                                response.getBody());

                assertEquals(50L, body.getSessionId());
                assertEquals(planId, body.getPlanId());
                assertEquals(userId, body.getUserId());
                assertEquals("Algorithms Plan", body.getTitle());
                assertEquals("ACTIVE", body.getStatus());
                assertEquals(60, body.getTotalMinutes());
                assertNotNull(body.getStartedAt());

                ArgumentCaptor<SessionActivity> captor = ArgumentCaptor.forClass(
                                SessionActivity.class);

                verify(
                                sessionActivityRepository,
                                times(2)).save(captor.capture());

                List<SessionActivity> savedActivities = captor.getAllValues();

                assertEquals(
                                "Review lecture notes",
                                savedActivities.get(0).getActivityName());

                assertEquals(
                                30,
                                savedActivities.get(0).getDurationMinutes());

                assertEquals(
                                0,
                                savedActivities.get(0).getActivityOrder());

                assertEquals(
                                "Week 4",
                                savedActivities.get(0).getNote());

                assertFalse(
                                savedActivities.get(0).getIsCompleted());

                assertEquals(
                                "Practice questions",
                                savedActivities.get(1).getActivityName());

                assertEquals(
                                30,
                                savedActivities.get(1).getDurationMinutes());

                assertEquals(
                                1,
                                savedActivities.get(1).getActivityOrder());

                assertEquals(
                                "Tutorial set",
                                savedActivities.get(1).getNote());

                assertFalse(
                                savedActivities.get(1).getIsCompleted());
        }

        @Test
        void startSessionFromPlan_nonExistentPlan_returnsNotFound() {
                // Tests that an invalid plan ID returns a clear not-found response.

                Long planId = 999L;
                Long userId = 1L;

                when(studyPlanRepository.findById(planId))
                                .thenReturn(Optional.empty());

                ResponseEntity<?> response = studyPlanService.startSessionFromPlan(
                                planId,
                                userId);

                assertEquals(
                                HttpStatus.NOT_FOUND,
                                response.getStatusCode());

                assertEquals(
                                "Plan not found",
                                response.getBody());

                verifyNoInteractions(
                                planActivityRepository,
                                studySessionRepository,
                                sessionActivityRepository);
        }

        @Test
        void updatePlan_validRequest_updatesPlan() {
                // Tests that valid changes are applied to an existing study plan.

                Long userId = 1L;
                Long planId = 10L;

                User user = User.builder()
                                .userId(userId)
                                .build();

                StudyPlan plan = StudyPlan.builder()
                                .planId(planId)
                                .user(user)
                                .title("Old Title")
                                .goal("Old Goal")
                                .note("Old Note")
                                .totalMinutes(60)
                                .build();

                StudyPlanDto.UpdateRequest request = new StudyPlanDto.UpdateRequest();

                request.setPlanId(planId);
                request.setUserId(userId);
                request.setTitle("Updated Title");
                request.setGoal("Updated Goal");
                request.setNote("Updated Note");
                request.setTotalMinutes(120);

                when(studyPlanRepository.findById(planId))
                                .thenReturn(Optional.of(plan));

                when(studyPlanRepository.save(any(StudyPlan.class)))
                                .thenAnswer(invocation -> invocation.getArgument(0));

                ResponseEntity<?> response = studyPlanService.updatePlan(request);

                assertEquals(HttpStatus.OK, response.getStatusCode());

                StudyPlanDto.Response body = assertInstanceOf(
                                StudyPlanDto.Response.class,
                                response.getBody());

                assertEquals("Updated Title", body.getTitle());
                assertEquals("Updated Goal", body.getGoal());
                assertEquals("Updated Note", body.getNote());
                assertEquals(120, body.getTotalMinutes());

                verify(studyPlanRepository).save(plan);
        }

        @Test
        void updatePlan_invalidRequest_returns400() {
                Long userId = 1L;
                Long planId = 10L;

                User user = User.builder()
                                .userId(userId)
                                .build();

                StudyPlan plan = StudyPlan.builder()
                                .planId(planId)
                                .user(user)
                                .title("Old Title")
                                .goal("Old Goal")
                                .note("Old Note")
                                .totalMinutes(60)
                                .build();

                StudyPlanDto.UpdateRequest request = new StudyPlanDto.UpdateRequest();

                request.setPlanId(null);
                request.setUserId(userId);
                request.setTitle("Updated Title");
                request.setGoal("Updated Goal");
                request.setNote("Updated Note");
                request.setTotalMinutes(120);

                ResponseEntity<?> response = studyPlanService.updatePlan(request);

                assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
                assertEquals("Missing required fields", response.getBody());
        }

        @Test
        void updatePlan_validRequest_noPlanFound_returns404() {
                Long userId = 1L;
                Long planId = 10L;

                StudyPlanDto.UpdateRequest request = new StudyPlanDto.UpdateRequest();

                request.setPlanId(planId);
                request.setUserId(userId);
                request.setTitle("Updated Title");
                request.setGoal("Updated Goal");
                request.setNote("Updated Note");
                request.setTotalMinutes(120);

                when(studyPlanRepository.findById(planId))
                                .thenReturn(Optional.empty());

                ResponseEntity<?> response = studyPlanService.updatePlan(request);

                assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
                assertEquals("Plan not found", response.getBody());
        }

        @Test
        void updatePlan_validRequest_anotherUsersPlan_returns404() {
                Long userId = 1L;
                Long planId = 10L;

                User user = User.builder()
                                .userId(20L)
                                .build();

                StudyPlan plan = StudyPlan.builder()
                                .planId(planId)
                                .user(user)
                                .title("Old Title")
                                .goal("Old Goal")
                                .note("Old Note")
                                .totalMinutes(60)
                                .build();

                StudyPlanDto.UpdateRequest request = new StudyPlanDto.UpdateRequest();

                request.setPlanId(planId);
                request.setUserId(userId);
                request.setTitle("Updated Title");
                request.setGoal("Updated Goal");
                request.setNote("Updated Note");
                request.setTotalMinutes(120);

                when(studyPlanRepository.findById(planId))
                                .thenReturn(Optional.of(plan));

                ResponseEntity<?> response = studyPlanService.updatePlan(request);

                assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
                assertEquals("Not your plan", response.getBody());
        }

        @Test
        void deletePlan_validOwner_deletesPlan() {
                // Tests that the owner can successfully delete their study plan.

                Long userId = 1L;
                Long planId = 10L;

                User user = User.builder()
                                .userId(userId)
                                .build();

                StudyPlan plan = StudyPlan.builder()
                                .planId(planId)
                                .user(user)
                                .title("Algorithms Plan")
                                .totalMinutes(60)
                                .build();

                when(studyPlanRepository.findById(planId))
                                .thenReturn(Optional.of(plan));

                ResponseEntity<?> response = studyPlanService.deletePlan(planId, userId);

                assertEquals(HttpStatus.OK, response.getStatusCode());
                assertEquals("Plan deleted", response.getBody());

                verify(studyPlanRepository).delete(plan);
        }

        @Test
        void deletePlan_invalidRequest_returns404() {
                Long userId = 1L;
                Long planId = 10L;

                when(studyPlanRepository.findById(planId))
                                .thenReturn(Optional.empty());

                ResponseEntity<?> response = studyPlanService.deletePlan(planId, userId);

                assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
                assertEquals("Plan not found", response.getBody());
        }

        @Test
        void deletePlan_invalidRequest_notUsersPlan_returns403() {
                Long userId = 1L;
                Long planId = 10L;

                User user = User.builder()
                                .userId(20L)
                                .build();

                StudyPlan plan = StudyPlan.builder()
                                .planId(planId)
                                .user(user)
                                .title("Algorithms Plan")
                                .totalMinutes(60)
                                .build();

                when(studyPlanRepository.findById(planId))
                                .thenReturn(Optional.of(plan));

                ResponseEntity<?> response = studyPlanService.deletePlan(planId, userId);

                assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
                assertEquals("Not your plan", response.getBody());
        }

        @Test
        void getPlanById_validOwner_returnsPlan() {
                // Tests that the owner can retrieve the correct study plan by ID.

                Long userId = 1L;
                Long planId = 10L;

                User user = User.builder()
                                .userId(userId)
                                .build();

                StudyPlan plan = StudyPlan.builder()
                                .planId(planId)
                                .user(user)
                                .title("Algorithms Plan")
                                .goal("Prepare for exam")
                                .totalMinutes(90)
                                .build();

                when(studyPlanRepository.findById(planId))
                                .thenReturn(Optional.of(plan));

                ResponseEntity<StudyPlanDto.Response> response = studyPlanService.getPlanById(planId, userId);

                assertEquals(HttpStatus.OK, response.getStatusCode());
                assertNotNull(response.getBody());

                assertEquals(planId, response.getBody().getPlanId());
                assertEquals(userId, response.getBody().getUserId());
                assertEquals(
                                "Algorithms Plan",
                                response.getBody().getTitle());
                assertEquals(
                                90,
                                response.getBody().getTotalMinutes());
        }

        @Test
        void listPlansForUser_validUser_returnsPlans() {
                // Tests that all saved plans for a valid user are returned.

                Long userId = 1L;

                User user = User.builder()
                                .userId(userId)
                                .build();

                StudyPlan plan = StudyPlan.builder()
                                .planId(10L)
                                .user(user)
                                .title("Algorithms Plan")
                                .totalMinutes(60)
                                .build();

                when(userRepository.findById(userId))
                                .thenReturn(Optional.of(user));

                when(studyPlanRepository
                                .findByUserOrderByCreatedAtDesc(user))
                                .thenReturn(List.of(plan));

                ResponseEntity<List<StudyPlanDto.Response>> response = studyPlanService.listPlansForUser(userId);

                assertEquals(HttpStatus.OK, response.getStatusCode());
                assertNotNull(response.getBody());
                assertEquals(1, response.getBody().size());

                assertEquals(
                                "Algorithms Plan",
                                response.getBody().get(0).getTitle());
        }

        @Test
        void saveSessionAsPlan_validSession_createsPlanWithActivities() {
                // Tests that a study session can be saved as a plan with its activities copied.

                Long userId = 1L;
                Long sessionId = 50L;

                User user = User.builder()
                                .userId(userId)
                                .build();

                StudySession session = StudySession.builder()
                                .sessionId(sessionId)
                                .user(user)
                                .title("Algorithms Session")
                                .status("ACTIVE")
                                .totalMinutes(60)
                                .build();

                SessionActivity sessionActivity = SessionActivity.builder()
                                .studySession(session)
                                .activityName("Practice questions")
                                .durationMinutes(30)
                                .activityOrder(1)
                                .note("Tutorial questions")
                                .isCompleted(false)
                                .build();

                when(studySessionRepository.findById(sessionId))
                                .thenReturn(Optional.of(session));

                when(studyPlanRepository.save(any(StudyPlan.class)))
                                .thenAnswer(invocation -> {
                                        StudyPlan plan = invocation.getArgument(0);

                                        plan.setPlanId(20L);
                                        return plan;
                                });

                when(sessionActivityRepository
                                .findByStudySession_SessionIdOrderByActivityOrderAsc(
                                                sessionId))
                                .thenReturn(List.of(sessionActivity));

                ResponseEntity<?> response = studyPlanService.saveSessionAsPlan(
                                sessionId,
                                userId);

                assertEquals(HttpStatus.OK, response.getStatusCode());

                StudyPlanDto.Response body = assertInstanceOf(
                                StudyPlanDto.Response.class,
                                response.getBody());

                assertEquals(20L, body.getPlanId());
                assertEquals(userId, body.getUserId());
                assertEquals(
                                "Algorithms Session",
                                body.getTitle());
                assertEquals(60, body.getTotalMinutes());

                ArgumentCaptor<PlanActivity> captor = ArgumentCaptor.forClass(
                                PlanActivity.class);

                verify(planActivityRepository)
                                .save(captor.capture());

                PlanActivity savedActivity = captor.getValue();

                assertEquals(
                                "Practice questions",
                                savedActivity.getActivityName());
                assertEquals(
                                30,
                                savedActivity.getDurationMinutes());
                assertEquals(
                                1,
                                savedActivity.getActivityOrder());
                assertEquals(
                                "Tutorial questions",
                                savedActivity.getNote());
        }
}