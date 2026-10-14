package com.project.software_project.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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
import com.project.software_project.entities.StudySession;
import com.project.software_project.entities.User;
import com.project.software_project.repositories.SessionActivityRepository;
import com.project.software_project.repositories.StudySessionRepository;
import com.project.software_project.repositories.UserRepository;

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

    private StudySession session;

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
}
