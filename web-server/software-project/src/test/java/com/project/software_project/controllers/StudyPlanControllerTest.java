package com.project.software_project.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.project.software_project.BaseIntegrationTest;
import com.project.software_project.dtos.StudyPlanDto;
import com.project.software_project.infrastructure.storage.s3.S3Service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
public class StudyPlanControllerTest extends BaseIntegrationTest {

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void createPlan_validRequest() throws Exception {

        // Send request to the controller
        StudyPlanDto.CreateRequest request = new StudyPlanDto.CreateRequest();
        request.setUserId(1L);
        request.setTitle("Study Mock Tests");
        request.setGoal("Improve testing");
        request.setNote("Break the key tests up");
        request.setTotalMinutes(120);

        // // Send HTTP request
        mockMvc.perform(post("/api/plans")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andDo(print())
                .andExpect(status().isBadRequest())
                .andExpect(status().isOk()).andExpect(jsonPath("$.planId").exists())
                .andExpect(jsonPath("$.userId").value(1)).andExpect(jsonPath("$.title").value("Study Mock Tests"))
                .andExpect(jsonPath("$.goal").value("Improve testing"))
                .andExpect(jsonPath("$.note").value("Break the key tests up"))
                .andExpect(jsonPath("$.totalMinutes").value(120));

    }
}
