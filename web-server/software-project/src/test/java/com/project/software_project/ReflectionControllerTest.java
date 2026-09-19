package com.project.software_project;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.project.software_project.controllers.ReflectionController;
import com.project.software_project.dtos.ReflectionRequest;
import com.project.software_project.dtos.ReflectionResponse;
import com.project.software_project.service.ReflectionService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ReflectionController.class)
class ReflectionControllerTest {

    @Autowired
    private MockMvc mockMvc;

        @MockitoBean
    private ReflectionService reflectionService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void saveReflection_validRequest_returnsSavedReflection() throws Exception {
        ReflectionRequest request = new ReflectionRequest();
        request.setUserId(1L);
        request.setFocusRating(4);
        request.setEnergyLevel("Medium");

        ReflectionResponse response = ReflectionResponse.builder()
                .reflectionId(10L)
                .userId(1L)
                .focusRating(4)
                .energyLevel("Medium")
                .build();

        when(reflectionService.saveReflection(any(ReflectionRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/reflections")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reflectionId").value(10))
                .andExpect(jsonPath("$.userId").value(1));
    }

    @Test
    void saveReflection_focusRatingOutOfRange_returns400() throws Exception {
        ReflectionRequest request = new ReflectionRequest();
        request.setUserId(1L);
        request.setFocusRating(99); // out of 1-5 range
        request.setEnergyLevel("Medium");

        mockMvc.perform(post("/api/reflections")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void saveReflection_missingEnergyLevel_returns400() throws Exception {
        ReflectionRequest request = new ReflectionRequest();
        request.setUserId(1L);
        request.setFocusRating(4);
        // energyLevel left blank

        mockMvc.perform(post("/api/reflections")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}