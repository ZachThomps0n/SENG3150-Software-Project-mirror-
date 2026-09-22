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

        // Arrange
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

        // Act
        ResponseEntity<?> response = studyPlanService.createPlan(request);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());

        StudyPlanDto.Response body =
                assertInstanceOf(StudyPlanDto.Response.class, response.getBody());

        assertEquals(10L, body.getPlanId());
        assertEquals(userId, body.getUserId());
        assertEquals("Exam Study Plan", body.getTitle());
        assertEquals(120, body.getTotalMinutes());

        verify(studyPlanRepository).save(any(StudyPlan.class));
        }
}