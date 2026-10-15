package com.project.software_project.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.MediaType;

import com.project.software_project.BaseIntegrationTest;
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

import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
@Transactional
public class PlanActivityControllerTest extends BaseIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private StudyPlanRepository studyPlanRepository;
    @Autowired
    private PlanActivityRepository planActivityRepository;
    @Autowired
    private EntityManager entityManager;

    private StudyPlan plan;
    private PlanActivity activity;

    @BeforeEach
    void seed() {
        User user = userRepository.save(User.builder()
                .provider("GOOGLE")
                .googleSub("google-it-1")
                .build());

        plan = studyPlanRepository.save(StudyPlan.builder()
                .user(user)
                .title("Exam plan")
                .totalMinutes(120)
                .createdAt(LocalDateTime.now())
                .build());

        activity = planActivityRepository.save(PlanActivity.builder()
                .studyPlan(plan)
                .activityName("Old name")
                .durationMinutes(20)
                .activityOrder(1)
                .note("Old note")
                .build());
    }

    @Test
    void createActivity_validRequest_returns200_isSaved() throws Exception {
        long before = planActivityRepository.count();

        String json = """
                {
                  "planId": %d,
                  "activityName": "Practice questions",
                  "durationMinutes": 30,
                  "activityOrder": 2,
                  "note": "Chapter 3"
                }
                """.formatted(plan.getPlanId());

        mockMvc.perform(post("/api/plan-activities")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.planActivityId").isNumber())
                .andExpect(jsonPath("$.planId").value(plan.getPlanId()))
                .andExpect(jsonPath("$.activityName").value("Practice questions"))
                .andExpect(jsonPath("$.durationMinutes").value(30));

        assertEquals(before + 1, planActivityRepository.count());
    }

    @Test
    void createActivity_missingPlanId_returns400() throws Exception {
        long before = planActivityRepository.count();

        String json = """
                {
                  "activityName": "Practice questions",
                  "durationMinutes": 30,
                  "activityOrder": 2
                }
                """;

        mockMvc.perform(post("/api/plan-activities")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Missing required fields"));

        assertEquals(before, planActivityRepository.count());
    }

    @Test
    void createActivity_unknownPlan_returns404() throws Exception {
        String json = """
                {
                  "planId": 999999999,
                  "activityName": "Practice questions",
                  "durationMinutes": 30,
                  "activityOrder": 2
                }
                """;

        mockMvc.perform(post("/api/plan-activities")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Study plan not found"));
    }

    @Test
    void updateActivity_validRequest_returns200_isSaved() throws Exception {
        String json = """
                {
                  "activityName": "Updated name",
                  "durationMinutes": 45
                }
                """;

        mockMvc.perform(put("/api/plan-activities/{id}", activity.getPlanActivityId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.planActivityId").value(activity.getPlanActivityId()))
                .andExpect(jsonPath("$.activityName").value("Updated name"))
                .andExpect(jsonPath("$.durationMinutes").value(45))
                .andExpect(jsonPath("$.note").value("Old note")); // not provided, unchanged

        entityManager.flush();
        entityManager.clear();

        PlanActivity reloaded = planActivityRepository
                .findById(activity.getPlanActivityId()).orElseThrow();
        assertEquals("Updated name", reloaded.getActivityName());
        assertEquals(45, reloaded.getDurationMinutes());
        assertEquals("Old note", reloaded.getNote());
    }

    @Test
    void updateActivity_unknownId_returns404() throws Exception {
        mockMvc.perform(put("/api/plan-activities/{id}", 999_999_999L)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"activityName\": \"x\"}"))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Plan activity not found"));
    }

    @Test
    void deleteActivity_existing_returns200AndRemovesRow() throws Exception {
        Long id = activity.getPlanActivityId();

        mockMvc.perform(delete("/api/plan-activities/{id}", id))
                .andExpect(status().isOk());

        entityManager.flush();
        entityManager.clear();

        assertTrue(planActivityRepository.findById(id).isEmpty());
    }

    @Test
    void deleteActivity_unknownId_returns404() throws Exception {
        mockMvc.perform(delete("/api/plan-activities/{id}", 999_999_999L))
                .andExpect(status().isNotFound());
    }

    @Test
    void listActivities_returns200WithActivitiesSortedByOrder() throws Exception {
        // seeded `activity` has order 1; saving a lower order afterwards proves the
        // query sorts
        planActivityRepository.save(PlanActivity.builder()
                .studyPlan(plan)
                .activityName("Warm-up")
                .durationMinutes(5)
                .activityOrder(0)
                .build());

        entityManager.flush();
        entityManager.clear();

        mockMvc.perform(get("/api/plan-activities")
                .param("planId", plan.getPlanId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].activityName").value("Warm-up"))
                .andExpect(jsonPath("$[0].activityOrder").value(0))
                .andExpect(jsonPath("$[1].activityName").value("Old name"))
                .andExpect(jsonPath("$[1].activityOrder").value(1));
    }

    @Test
    void listActivities_unknownPlan_returns200WithEmptyList() throws Exception {
        mockMvc.perform(get("/api/plan-activities").param("planId", "999999999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void listActivities_missingPlanIdParam_returns400() throws Exception {
        mockMvc.perform(get("/api/plan-activities"))
                .andExpect(status().isBadRequest());
    }

}
