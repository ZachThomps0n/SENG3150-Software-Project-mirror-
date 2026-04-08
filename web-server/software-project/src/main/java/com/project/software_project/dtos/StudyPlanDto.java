package com.project.software_project.dtos;

import java.time.LocalDateTime;

import lombok.Data;

public class StudyPlanDto {

    @Data
    public static class CreateRequest {
        private Long userId;
        private String title;
        private String goal;
        private String note;
        private Integer totalMinutes;
    }

    @Data
    public static class UpdateRequest {
        private Long planId;
        private Long userId;
        private String title;
        private String goal;
        private String note;
        private Integer totalMinutes;
    }

    @Data
    public static class Response {
        private Long planId;
        private Long userId;
        private String title;
        private String goal;
        private String note;
        private Integer totalMinutes;
        private LocalDateTime createdAt;
        private Long sessionsCompleted;
    }
}