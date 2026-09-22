package com.project.software_project.controllers;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.project.software_project.dtos.StudySessionDto;
import com.project.software_project.service.StudyPlanService;
import com.project.software_project.service.StudySessionService;

@ExtendWith(MockitoExtension.class)
class StudySessionControllerAcceptanceTest {

    private MockMvc mockMvc;

    @Mock
    private StudySessionService studySessionService;

    @Mock
    private StudyPlanService studyPlanService;

    @BeforeEach
    void setUp() {
        StudySessionController controller =
                new StudySessionController(studyPlanService);

        ReflectionTestUtils.setField(
                controller,
                "studySessionService",
                studySessionService
        );

        mockMvc = MockMvcBuilders
                .standaloneSetup(controller)
                .build();
    }

    @Test
    void validPost_returnsCreatedSessionWithId() throws Exception {
        StudySessionDto.Response response = new StudySessionDto.Response();
        response.setSessionId(10L);
        response.setUserId(1L);
        response.setTitle("Algorithms Study");
        response.setStatus("ACTIVE");
        response.setTotalMinutes(30);

        doReturn(ResponseEntity.ok(response))
                .when(studySessionService)
                .createSession(any(StudySessionDto.CreateRequest.class));

        mockMvc.perform(post("/api/study-sessions")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "userId": 1,
                      "courseId": 2,
                      "title": "Algorithms Study",
                      "totalMinutes": 30
                    }
                    """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sessionId").value(10))
                .andExpect(jsonPath("$.title").value("Algorithms Study"));
    }

    @Test
    void invalidPost_returnsBadRequestNotServerError() throws Exception {
        doReturn(ResponseEntity.badRequest().body("Missing required fields"))
                .when(studySessionService)
                .createSession(any(StudySessionDto.CreateRequest.class));

        mockMvc.perform(post("/api/study-sessions")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "userId": 1,
                      "courseId": 2,
                      "title": "",
                      "totalMinutes": 30
                    }
                    """))
                .andExpect(status().isBadRequest());
    }
}