package com.project.software_project.infrastructure.openAI.dtos;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

public class StudySessionGenerationDto {
    
    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class AIGenerationResponse {
        private List<StudySessionItem> sessionItems;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class StudySessionItem {
        private String heading;
        private String description;
        private Long duration;
    }
}
