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
import com.project.software_project.entities.SessionActivity;
import com.project.software_project.entities.StudySession;
import com.project.software_project.entities.User;
import com.project.software_project.repositories.SessionActivityRepository;
import com.project.software_project.repositories.StudySessionRepository;
import com.project.software_project.repositories.UserRepository;

import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
@Transactional
public class StudyActivityControllerTest extends BaseIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private StudySessionRepository studySessionRepository;

    @Autowired
    private SessionActivityRepository sessionActivityRepository;

    @Autowired
    private EntityManager entityManager;

    private StudySession session;
    private SessionActivity activity;

    @BeforeEach
    void seed() {
        User user = userRepository.save(User.builder()
                .provider("GOOGLE")
                .googleSub("google-it-1")
                .build());

        session = studySessionRepository.save(StudySession.builder()
                .user(user)
                .title("Exam prep")
                .status("ACTIVE")
                .startedAt(LocalDateTime.now())
                .totalMinutes(60)
                .build());

        activity = sessionActivityRepository.save(SessionActivity.builder()
                .studySession(session)
                .activityName("Old name")
                .durationMinutes(20)
                .activityOrder(1)
                .note("Old note")
                .isCompleted(false)
                .build());
    }

    @Test
    void createActivity_validRequest_returns200_isSaved() throws Exception {
        long existingActivityCount = sessionActivityRepository.count();

        String json = """
                {
                  "sessionId": %d,
                  "activityName": "Practice questions",
                  "durationMinutes": 30,
                  "activityOrder": 1,
                  "note": "Chapter 3"
                }
                """.formatted(session.getSessionId());

        mockMvc.perform(post("/api/session-activities")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sessionActivityId").isNumber())
                .andExpect(jsonPath("$.sessionId").value(session.getSessionId()))
                .andExpect(jsonPath("$.activityName").value("Practice questions"))
                .andExpect(jsonPath("$.durationMinutes").value(30))
                .andExpect(jsonPath("$.isCompleted").value(false));

        assertEquals(existingActivityCount + 1, sessionActivityRepository.count());
    }

    @Test
    void createActivity_missingActivityName_returns400() throws Exception {
        long existingActivityCount = sessionActivityRepository.count();

        String json = """
                {
                  "sessionId": %d,
                  "durationMinutes": 30,
                  "activityOrder": 1
                }
                """.formatted(session.getSessionId());

        mockMvc.perform(post("/api/session-activities")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Missing or invalid required fields"));

        assertEquals(existingActivityCount, sessionActivityRepository.count());
    }

    @Test
    void updateActivity_validRequest_returns200_isSaved() throws Exception {
        String json = """
                {
                  "activityName": "Updated Name",
                  "durationMinutes": 45,
                  "isCompleted": true
                }
                """;

        mockMvc.perform(put("/api/session-activities/{id}", activity.getSessionActivityId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sessionActivityId").value(activity.getSessionActivityId()))
                .andExpect(jsonPath("$.activityName").value("Updated Name"))
                .andExpect(jsonPath("$.durationMinutes").value(45))
                .andExpect(jsonPath("$.isCompleted").value(true))
                .andExpect(jsonPath("$.note").value("Old note"));

        entityManager.flush();
        entityManager.clear();

        SessionActivity reloaded = sessionActivityRepository
                .findById(activity.getSessionActivityId()).orElseThrow();
        assertEquals("Updated Name", reloaded.getActivityName());
        assertEquals(45, reloaded.getDurationMinutes());
        assertTrue(reloaded.getIsCompleted());
        assertEquals("Old note", reloaded.getNote());
    }

    @Test
    void updateActivity_invalidDuration_returns400() throws Exception {
        String json = """
                {
                  "durationMinutes": 0
                }
                """;

        mockMvc.perform(put("/api/session-activities/{id}", activity.getSessionActivityId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Duration must be greater than 0"));

        entityManager.flush();
        entityManager.clear();

        SessionActivity reloaded = sessionActivityRepository
                .findById(activity.getSessionActivityId()).orElseThrow();
        assertEquals("Old name", reloaded.getActivityName());
        assertEquals(20, reloaded.getDurationMinutes());
    }

    @Test
    void deleteActivity_existing_returns200AndRemovesRow() throws Exception {
        Long id = activity.getSessionActivityId();

        mockMvc.perform(delete("/api/session-activities/{id}", id))
                .andExpect(status().isOk())
                .andExpect(content().string("Session activity deleted"));

        entityManager.flush();
        entityManager.clear();

        assertTrue(sessionActivityRepository.findById(id).isEmpty());
    }

    @Test
    void deleteActivity_unknownId_returns404() throws Exception {
        mockMvc.perform(delete("/api/session-activities/{id}", 999_999_999L))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Session activity not found"));
    }

    @Test
    void listActivities_returns200WithActivitiesSortedByOrder() throws Exception {
        sessionActivityRepository.save(SessionActivity.builder()
                .studySession(session)
                .activityName("Warm-up")
                .durationMinutes(5)
                .activityOrder(0)
                .isCompleted(false)
                .build());

        entityManager.flush();
        entityManager.clear();

        mockMvc.perform(get("/api/session-activities")
                .param("sessionId", session.getSessionId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].activityName").value("Warm-up"))
                .andExpect(jsonPath("$[0].activityOrder").value(0))
                .andExpect(jsonPath("$[1].activityName").value("Old name"))
                .andExpect(jsonPath("$[1].activityOrder").value(1));
    }

    @Test
    void listActivities_unknownSession_returns200WithEmptyList() throws Exception {
        mockMvc.perform(get("/api/session-activities").param("sessionId", "999999999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void listActivities_missingSessionIdParam_returns400() throws Exception {
        mockMvc.perform(get("/api/session-activities"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void markActivityComplete_returns200() throws Exception {
        Long id = activity.getSessionActivityId();

        mockMvc.perform(post("/api/session-activities/{id}/complete", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sessionActivityId").value(id))
                .andExpect(jsonPath("$.isCompleted").value(true));

        entityManager.flush();
        entityManager.clear();

        assertTrue(sessionActivityRepository.findById(id).orElseThrow().getIsCompleted());
    }

    @Test
    void markActivityComplete_returnsNotFound() throws Exception {
        mockMvc.perform(post("/api/session-activities/{id}/complete", 999_999_999L))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Session activity not found"));
    }

    @Test
    void markActivityIncomplete_returns200() throws Exception {
        Long id = activity.getSessionActivityId();

        activity.setIsCompleted(true);
        sessionActivityRepository.save(activity);
        entityManager.flush();
        entityManager.clear();

        mockMvc.perform(post("/api/session-activities/{id}/incomplete", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isCompleted").value(false));

        entityManager.flush();
        entityManager.clear();

        assertFalse(sessionActivityRepository.findById(id).orElseThrow().getIsCompleted());
    }

    @Test
    void markActivityIncomplete_returnsNotFound() throws Exception {
        mockMvc.perform(post("/api/session-activities/{id}/incomplete", 999_999_999L))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Session activity not found"));
    }

}
