package com.project.software_project.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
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
import com.project.software_project.entities.StudyPlan;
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

        System.out.println("=== STARTING TEST: Create Study Plan - Golden Path ===");

        // ARRANGE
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
        request.setNote("Focus on difficult topics");
        request.setTotalMinutes(120);

        System.out.println("1. Created valid study plan request");
        System.out.println("   User ID: " + request.getUserId());
        System.out.println("   Title: " + request.getTitle());
        System.out.println("   Total Minutes: " + request.getTotalMinutes());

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

        System.out.println("2. Mocked database dependencies");
        System.out.println("   UserRepository will return the test user");
        System.out.println("   StudyPlanRepository will simulate saving plan ID 10");


        // ACT
        ResponseEntity<?> response =
                studyPlanService.createPlan(request);

        System.out.println("3. createPlan() method executed");


        // ASSERT RESPONSE STATUS
        assertEquals(
                HttpStatus.OK,
                response.getStatusCode(),
                "Expected createPlan() to return HTTP 200 OK"
        );

        System.out.println("4. PASSED: Response status was 200 OK");

        assertNotNull(
                response.getBody(),
                "Expected response body to contain the created study plan"
        );

        System.out.println("5. PASSED: Response body was not null");


        StudyPlanDto.Response body =
                (StudyPlanDto.Response) response.getBody();


        // ASSERT RETURNED VALUES
        assertEquals(
                10L,
                body.getPlanId(),
                "Expected saved plan ID to be 10"
        );

        assertEquals(
                userId,
                body.getUserId(),
                "Expected returned user ID to match request user ID"
        );

        assertEquals(
                "Exam Study Plan",
                body.getTitle(),
                "Expected returned title to match request title"
        );

        assertEquals(
                "Prepare for final exam",
                body.getGoal(),
                "Expected returned goal to match request goal"
        );

        assertEquals(
                "Focus on difficult topics",
                body.getNote(),
                "Expected returned note to match request note"
        );

        assertEquals(
                120,
                body.getTotalMinutes(),
                "Expected returned total minutes to be 120"
        );

        assertEquals(
                0L,
                body.getSessionsCompleted(),
                "Expected new plan to have zero completed sessions"
        );

        assertNotNull(
                body.getCreatedAt(),
                "Expected createdAt timestamp to be generated"
        );

        System.out.println("6. PASSED: Returned study plan contains correct values");


        // CAPTURE WHAT WAS ACTUALLY SAVED
        ArgumentCaptor<StudyPlan> planCaptor =
                ArgumentCaptor.forClass(StudyPlan.class);

        verify(studyPlanRepository).save(planCaptor.capture());

        StudyPlan savedPlan = planCaptor.getValue();

        System.out.println("7. Captured StudyPlan passed to repository");


        // ASSERT SAVED ENTITY
        assertEquals(
                user,
                savedPlan.getUser(),
                "Expected correct user to be attached to saved plan"
        );

        assertEquals(
                "Exam Study Plan",
                savedPlan.getTitle(),
                "Expected correct title to be saved"
        );

        assertEquals(
                "Prepare for final exam",
                savedPlan.getGoal(),
                "Expected correct goal to be saved"
        );

        assertEquals(
                "Focus on difficult topics",
                savedPlan.getNote(),
                "Expected correct note to be saved"
        );

        assertEquals(
                120,
                savedPlan.getTotalMinutes(),
                "Expected correct total minutes to be saved"
        );

        assertNotNull(
                savedPlan.getCreatedAt(),
                "Expected saved plan to have a creation timestamp"
        );

        System.out.println("8. PASSED: Correct StudyPlan was sent to repository");


        // VERIFY DEPENDENCIES
        verify(userRepository).findById(userId);

        verify(studySessionRepository)
                .countByPlanIdAndStatus(10L, "COMPLETED");

        System.out.println("9. PASSED: Expected repository methods were called");

        System.out.println("=== TEST PASSED: Study plan was created successfully ===");
        }
}