package com.project.software_project.dtos;

import lombok.Data;

public class PlanActivityDto {

    @Data
    public static class CreateRequest {
        private Long planId;
        private String activityName;
        private Integer durationMinutes;
        private Integer activityOrder;
        private String note;
    }

    @Data
    public static class UpdateRequest {
        private Long planActivityId;
        private String activityName;
        private Integer durationMinutes;
        private Integer activityOrder;
        private String note;
    }

    @Data
    public static class Response {
        private Long planActivityId;
        private Long planId;
        private String activityName;
        private Integer durationMinutes;
        private Integer activityOrder;
        private String note;
    }
}