package com.project.software_project.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.project.software_project.BaseIntegrationTest;
import com.project.software_project.dtos.StudyPlanDto;
import com.project.software_project.entities.User;
import com.project.software_project.repositories.UserRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@Transactional
public class StudyPlanControllerTest extends BaseIntegrationTest {

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void createPlan_validRequest() throws Exception {
        User user = userRepository.save(
                User.builder().provider("GOOGLE").googleSub("test-sub").build());

        // Send request to the controller
        StudyPlanDto.CreateRequest request = new StudyPlanDto.CreateRequest();
        request.setUserId(user.getUserId());
        request.setTitle("Study Mock Tests");
        request.setGoal("Improve testing");
        request.setNote("Break the key tests up");
        request.setTotalMinutes(120);

        // // Send HTTP request
        mockMvc.perform(post("/api/plans")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(status().isOk()).andExpect(jsonPath("$.planId").exists())
                .andExpect(jsonPath("$.userId").value(user.getUserId()))
                .andExpect(jsonPath("$.title").value("Study Mock Tests"))
                .andExpect(jsonPath("$.goal").value("Improve testing"))
                .andExpect(jsonPath("$.note").value("Break the key tests up"))
                .andExpect(jsonPath("$.totalMinutes").value(120));

    }
}
