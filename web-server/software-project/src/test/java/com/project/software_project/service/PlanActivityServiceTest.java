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
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.project.software_project.dtos.PlanActivityDto;
import com.project.software_project.entities.PlanActivity;
import com.project.software_project.entities.SessionActivity;
import com.project.software_project.entities.StudyPlan;
import com.project.software_project.repositories.PlanActivityRepository;
import com.project.software_project.repositories.StudyPlanRepository;

@ExtendWith(MockitoExtension.class)
public class PlanActivityServiceTest {

    @Mock
    private PlanActivityRepository planActivityRepository;

    @Mock
    private StudyPlanRepository studyPlanRepository;

    @InjectMocks
    private PlanActivityService planActivityService;

    @Test
    void validRequest_createPlan_saved() {
        StudyPlan plan = StudyPlan.builder().planId(1L).build();

        PlanActivityDto.CreateRequest request = new PlanActivityDto.CreateRequest();
        request.setPlanId(1L);
        request.setActivityName("New plan activity");
        request.setActivityOrder(1);
        request.setDurationMinutes(30);

        when(studyPlanRepository.findById(1L)).thenReturn(Optional.of(plan));
        when(planActivityRepository.save(any(PlanActivity.class)))
                .thenAnswer(inv -> {
                    PlanActivity p = inv.getArgument(0);
                    p.setPlanActivityId(1L);
                    return p;
                });

        ResponseEntity<?> response = planActivityService.createActivity(request);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        PlanActivityDto.Response body = assertInstanceOf(PlanActivityDto.Response.class, response.getBody());
        assertEquals(1L, body.getPlanId());
        assertEquals(1L, body.getPlanActivityId());
        assertEquals("New plan activity", body.getActivityName());
        assertEquals(30, body.getDurationMinutes());
    }

    @Test
    void invalidRequest_createPlan() {
        PlanActivityDto.CreateRequest request = new PlanActivityDto.CreateRequest();
        request.setPlanId(null);
        request.setActivityName("New plan activity");
        request.setActivityOrder(1);
        request.setDurationMinutes(30);

        ResponseEntity<?> response = planActivityService.createActivity(request);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Missing required fields", response.getBody());
    }

    @Test
    void validRequest_createPlan_planNotFound() {
        PlanActivityDto.CreateRequest request = new PlanActivityDto.CreateRequest();
        request.setPlanId(1L);
        request.setActivityName("New plan activity");
        request.setActivityOrder(1);
        request.setDurationMinutes(30);

        when(studyPlanRepository.findById(1L)).thenReturn(Optional.empty());

        ResponseEntity<?> response = planActivityService.createActivity(request);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Study plan not found", response.getBody());
    }

    private PlanActivity existingPlanActivity() {
        StudyPlan plan = StudyPlan.builder().planId(1L).build();
        return PlanActivity.builder()
                .planActivityId(50L)
                .studyPlan(plan)
                .activityName("Old name")
                .durationMinutes(20)
                .activityOrder(2)
                .note("Old note")
                .build();
    }

    private PlanActivityDto.UpdateRequest updateRequest() {
        PlanActivityDto.UpdateRequest request = new PlanActivityDto.UpdateRequest();
        request.setPlanActivityId(50L);
        return request;
    }

    @Test
    void updateActivity_allFields_updatesAndSaves() {
        PlanActivity existing = existingPlanActivity();
        PlanActivityDto.UpdateRequest request = updateRequest();
        request.setActivityName("New name");
        request.setDurationMinutes(45);
        request.setActivityOrder(3);
        request.setNote("New note");

        when(planActivityRepository.findById(50L)).thenReturn(Optional.of(existing));
        when(planActivityRepository.save(any(PlanActivity.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        ResponseEntity<?> response = planActivityService.updateActivity(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        PlanActivityDto.Response body = assertInstanceOf(PlanActivityDto.Response.class, response.getBody());
        assertEquals(50L, body.getPlanActivityId());
        assertEquals(1L, body.getPlanId());
        assertEquals("New name", body.getActivityName());
        assertEquals(45, body.getDurationMinutes());
        assertEquals(3, body.getActivityOrder());
        assertEquals("New note", body.getNote());
        verify(planActivityRepository).save(existing);
    }

    @Test
    void updateActivity_onlyNameProvided_otherFieldsUnchanged() {
        PlanActivity existing = existingPlanActivity();
        PlanActivityDto.UpdateRequest request = updateRequest();
        request.setActivityName("New name");

        when(planActivityRepository.findById(50L)).thenReturn(Optional.of(existing));
        when(planActivityRepository.save(any(PlanActivity.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        ResponseEntity<?> response = planActivityService.updateActivity(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("New name", existing.getActivityName());
        assertEquals(20, existing.getDurationMinutes());
        assertEquals(2, existing.getActivityOrder());
        assertEquals("Old note", existing.getNote());
    }

    @Test
    void updateActivity_nothingProvided_stillSavesAndReturns200() {
        PlanActivity existing = existingPlanActivity();

        when(planActivityRepository.findById(50L)).thenReturn(Optional.of(existing));
        when(planActivityRepository.save(any(PlanActivity.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        ResponseEntity<?> response = planActivityService.updateActivity(updateRequest());

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Old name", existing.getActivityName());
        verify(planActivityRepository).save(existing);
    }

    @Test
    void updateActivity_nullId_returns400() {
        PlanActivityDto.UpdateRequest request = updateRequest();
        request.setPlanActivityId(null);

        ResponseEntity<?> response = planActivityService.updateActivity(request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Plan activity ID is required", response.getBody());
        verifyNoInteractions(planActivityRepository);
    }

    @Test
    void updateActivity_notFound_returns404() {
        PlanActivityDto.UpdateRequest request = updateRequest();
        request.setPlanActivityId(2L);

        when(planActivityRepository.findById(2L)).thenReturn(Optional.empty());

        ResponseEntity<?> response = planActivityService.updateActivity(request);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Plan activity not found", response.getBody());
        verify(planActivityRepository, never()).save(any());
    }

    @Test
    void updateActivity_blankName_isApplied() {
        PlanActivity existing = existingPlanActivity();
        PlanActivityDto.UpdateRequest request = updateRequest();
        request.setActivityName("   ");

        when(planActivityRepository.findById(50L)).thenReturn(Optional.of(existing));
        when(planActivityRepository.save(any(PlanActivity.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        planActivityService.updateActivity(request);

        assertEquals("   ", existing.getActivityName());
    }

    @Test
    void updateActivity_negativeDuration_isAccepted() {
        PlanActivity existing = existingPlanActivity();
        PlanActivityDto.UpdateRequest request = updateRequest();
        request.setDurationMinutes(-5);

        when(planActivityRepository.findById(50L)).thenReturn(Optional.of(existing));
        when(planActivityRepository.save(any(PlanActivity.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        ResponseEntity<?> response = planActivityService.updateActivity(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(-5, existing.getDurationMinutes());
    }

    @Test
    void validRequest_deleteActivity_removedFromPersistance() {
        PlanActivity existing = existingPlanActivity();

        when(planActivityRepository.findById(50L)).thenReturn(Optional.of(existing));

        ResponseEntity<?> response = planActivityService.deleteActivity(50L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Session activity deleted", response.getBody());
        verify(planActivityRepository).delete(existing);
    }

    @Test
    void invalidRequest_deleteActivity_activityNotFound() {
        when(planActivityRepository.findById(50L)).thenReturn(Optional.empty());

        ResponseEntity<?> response = planActivityService.deleteActivity(50L);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Session activity not found", response.getBody());
        verify(planActivityRepository, never()).delete(any());
    }

    private PlanActivity planActivityWithOrder(long id, StudyPlan plan, String name, int order) {
        return PlanActivity.builder()
                .planActivityId(id)
                .studyPlan(plan)
                .activityName(name)
                .durationMinutes(10)
                .activityOrder(order)
                .build();
    }

    @Test
    void listActivitiesForPlan_planExists_returnsMappedActivitiesInRepositoryOrder() {
        StudyPlan plan = StudyPlan.builder().planId(1L).build();
        PlanActivity first = planActivityWithOrder(1L, plan, "Review Notes", 1);
        PlanActivity second = planActivityWithOrder(2L, plan, "Practice Exam", 2);

        when(studyPlanRepository.findById(1L)).thenReturn(Optional.of(plan));
        when(planActivityRepository.findByStudyPlan_PlanIdOrderByActivityOrderAsc(1L))
                .thenReturn(List.of(first, second));

        ResponseEntity<List<PlanActivityDto.Response>> response = planActivityService.listActivitiesForPlan(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        List<PlanActivityDto.Response> body = response.getBody();
        assertNotNull(body);
        assertEquals(2, body.size());

        assertEquals(1L, body.get(0).getPlanId());
        assertEquals(1L, body.get(0).getPlanActivityId());
        assertEquals("Review Notes", body.get(0).getActivityName());
        assertEquals(1, body.get(0).getActivityOrder());

        assertEquals(2L, body.get(1).getPlanActivityId());
        assertEquals("Practice Exam", body.get(1).getActivityName());
    }

    @Test
    void listActivitiesForPlan_planExistsWithNoActivities_returnsEmptyList() {
        StudyPlan plan = StudyPlan.builder().planId(1L).build();

        when(studyPlanRepository.findById(1L)).thenReturn(Optional.of(plan));
        when(planActivityRepository.findByStudyPlan_PlanIdOrderByActivityOrderAsc(1L))
                .thenReturn(List.of());

        ResponseEntity<List<PlanActivityDto.Response>> response = planActivityService.listActivitiesForPlan(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().isEmpty());
    }

    @Test
    void listActivitiesForPlan_planDoesNotExist_returnsEmptyListWithoutQueryingActivities() {
        when(studyPlanRepository.findById(1L)).thenReturn(Optional.empty());

        ResponseEntity<List<PlanActivityDto.Response>> response = planActivityService.listActivitiesForPlan(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().isEmpty());
        verifyNoInteractions(planActivityRepository);
    }

}
