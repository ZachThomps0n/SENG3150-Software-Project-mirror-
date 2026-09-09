package com.project.software_project.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;

import com.project.software_project.dtos.StudyPlanDto;
import com.project.software_project.service.JwtService;
import com.project.software_project.service.StudyPlanService;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(com.project.software_project.controllers.StudyPlanController.class)
@AutoConfigureMockMvc(addFilters = false)
public class StudyPlanControllerTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private StudyPlanService studyPlanService;

    @MockitoBean
    private JwtService jwtService;

    @Test
    void createPlan_validRequest() throws Exception {

        // Send request to the controller
        StudyPlanDto.CreateRequest request = new StudyPlanDto.CreateRequest();
        request.setUserId(1L);
        request.setTitle("Study Mock Tests");
        request.setGoal("Improve testing");
        request.setNote("Break the key tests up");
        request.setTotalMinutes(120);

        // Response returned by the mocked service
        StudyPlanDto.Response response = new StudyPlanDto.Response();
        response.setPlanId(10L);
        response.setUserId(1L);
        response.setTitle("Study Mock Tests");
        response.setGoal("Improve testing");
        response.setNote("Break the key tests up");
        response.setTotalMinutes(120);

        Mockito.doReturn(ResponseEntity.ok(response))
                .when(studyPlanService)
                .createPlan(any(StudyPlanDto.CreateRequest.class));

        // Send HTTP request
        mockMvc.perform(post("/api/plans")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.planId").value(10))
                .andExpect(jsonPath("$.userId").value(1))
                .andExpect(jsonPath("$.title").value("Study Mock Tests"))
                .andExpect(jsonPath("$.goal").value("Improve testing"))
                .andExpect(jsonPath("$.note").value("Break the key tests up"))
                .andExpect(jsonPath("$.totalMinutes").value(120));

        // Verify the controller is actually calling the service
        Mockito.verify(studyPlanService)
                .createPlan(any(StudyPlanDto.CreateRequest.class));
    }
}
