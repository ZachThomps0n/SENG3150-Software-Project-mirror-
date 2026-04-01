package com.project.software_project.infrastructure.openAI.dtos;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;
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
        private String activity;
        private String notes;
        private Long duration;
        private String key;
        private String fileName;
        
        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate suggesstedDate;
    }
}
