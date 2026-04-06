package com.project.software_project.dtos;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import java.util.List;


import lombok.Data;

public class StudySessionDto {

    @Data
    public static class GenerateSessionRequest {
        private Long courseId;
        private Long userId;
        private Long duration;
        private String energy;
        private String goal;
    }
 @Data
    public static class CreateRequest {
        private Long userId;
        private Long planId;
        private Long courseId;
        private String title;
        private String status;
        private LocalDateTime startedAt;
        private LocalDateTime completedAt;
        private Integer totalMinutes;
    }

    @Data
    public static class UpdateRequest {
        private Long sessionId;
        private Long userId;
        private String title;
        private String status;
        private LocalDateTime startedAt;
        private LocalDateTime completedAt;
        private Integer totalMinutes;
    }

    @Data
    public static class Response {
        private Long sessionId;
        private Long planId;
        private Long userId;
        private String title;
        private String status;
        private LocalDateTime startedAt;
        private LocalDateTime completedAt;
        private Integer totalMinutes;
    }

    @Data
    public static class TemplateCreateRequest {
        private Long sessionId;
        private Long planId;
        private Long userId;
        private String title;
        private String status;
        private LocalDateTime startedAt;
        private LocalDateTime completedAt;
        private Integer totalMinutes;
    }
}