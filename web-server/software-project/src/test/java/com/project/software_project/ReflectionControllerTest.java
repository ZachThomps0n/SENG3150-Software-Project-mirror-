package com.project.software_project;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.project.software_project.controllers.ReflectionController;
import com.project.software_project.dtos.ReflectionRequest;
import com.project.software_project.dtos.ReflectionResponse;
import com.project.software_project.security.SecurityConfig;
import com.project.software_project.service.JwtService;
import com.project.software_project.service.ReflectionService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ReflectionController.class)
@Import(SecurityConfig.class)
class ReflectionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ReflectionService reflectionService;

    @MockitoBean
    private JwtService jwtService;

    @Autowired
    private ObjectMapper objectMapper;

    private static final String FAKE_TOKEN = "fake-jwt-token";

    private void stubValidToken() {
    when(jwtService.isValid(anyString())).thenReturn(true);
    when(jwtService.extractUserId(anyString())).thenReturn(1L);
    }
     
    // Acceptance test: valid request through the real controller + security filter chain returns 200 with the saved reflection.
    @Test
    void saveReflection_validRequest_returnsSavedReflection() throws Exception {
        stubValidToken();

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
                        .header("Authorization", "Bearer " + FAKE_TOKEN)
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reflectionId").value(10))
                .andExpect(jsonPath("$.userId").value(1));
    }

    // Acceptance test: an out-of-range focusRating is rejected by @Valid before reaching the service layer, returning 400.
    @Test
    void saveReflection_focusRatingOutOfRange_returns400() throws Exception {
        stubValidToken();

        ReflectionRequest request = new ReflectionRequest();
        request.setUserId(1L);
        request.setFocusRating(99); // out of 1-5 range
        request.setEnergyLevel("Medium");

        mockMvc.perform(post("/api/reflections")
                        .header("Authorization", "Bearer " + FAKE_TOKEN)
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    // Acceptance test: a missing required field (energyLevel) is rejected by @Valid before reaching the service layer, returning 400.
    @Test
    void saveReflection_missingEnergyLevel_returns400() throws Exception {
        stubValidToken();

        ReflectionRequest request = new ReflectionRequest();
        request.setUserId(1L);
        request.setFocusRating(4);
        // energyLevel left blank

        mockMvc.perform(post("/api/reflections")
                        .header("Authorization", "Bearer " + FAKE_TOKEN)
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    // Acceptance test: a request with no Authorization header is rejected by the real Spring Security filter chain (anyRequest().authenticated()).
    @Test
    void saveReflection_noAuthHeader_returns401or403() throws Exception {
        // No Authorization header at all - anyRequest().authenticated() should reject this
        ReflectionRequest request = new ReflectionRequest();
        request.setUserId(1L);
        request.setFocusRating(4);
        request.setEnergyLevel("Medium");

        mockMvc.perform(post("/api/reflections")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().is4xxClientError());
    }

    // Acceptance test: a valid authenticated request to retrieve a user's reflection history returns 200 with the list of reflections.
    @Test
    void getUserReflections_validRequest_returnsReflectionsList() throws Exception {
    stubValidToken();

    ReflectionResponse response = ReflectionResponse.builder()
            .reflectionId(10L)
            .userId(1L)
            .focusRating(4)
            .energyLevel("Medium")
            .build();

    when(reflectionService.getUserReflections(1L))
            .thenReturn(List.of(response));

    mockMvc.perform(get("/api/reflections/user/1")
                    .header("Authorization", "Bearer " + FAKE_TOKEN))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].reflectionId").value(10));
}

}