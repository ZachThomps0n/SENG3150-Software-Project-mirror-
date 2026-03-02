package com.project.software_project.dtos;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import lombok.Data;

public class StudySessionDto {

    @Data
    public static class CreateRequest {
        private Long userId;                 // For now; later you can derive from auth
        private String name;
        private String notes;
        private LocalDate sessionDate;
        private LocalTime startTime;
        private Integer durationMinutes;
        private List<String> subjects;
        private Long templateSourceId;       // Optional: if created from template
        private Boolean saveAsTemplate;      // Optional: create a template too
    }

    @Data
    public static class UpdateRequest {
        private Long sessionId;
        private Long userId;                 // Ownership check
        private String name;
        private String notes;
        private LocalDate sessionDate;
        private LocalTime startTime;
        private Integer durationMinutes;
        private List<String> subjects;
    }

    @Data
    public static class Response {
        private Long id;
        private Long userId;
        private String name;
        private String notes;
        private LocalDate sessionDate;
        private LocalTime startTime;
        private Integer durationMinutes;
        private List<String> subjects;
        private Boolean isTemplate;
        private Long templateSourceId;
    }

    @Data
    public static class TemplateCreateRequest {
        private Long sessionId;
        private Long userId;
        private String templateName;     // Allow renaming when saving as template
    }

    @Data
    public static class CreateFromTemplateRequest {
        private Long templateId;
        private Long userId;
        private LocalDate sessionDate;
        private LocalTime startTime;
    }
}