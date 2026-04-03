package com.project.software_project.dtos;

import lombok.Data;

public class SessionActivityDto {

    @Data
    public static class CreateRequest {
        private Long sessionId;
        private String activityName;
        private Integer durationMinutes;
        private Integer activityOrder;
        private String note;
<<<<<<< HEAD
        private Boolean isCompleted; 
=======
        private Boolean isCompleted;
>>>>>>> 544075a (Upload study sessions, and activities based and provide activities from the recently inserted sessions ID)
    }

    @Data
    public static class UpdateRequest {
        private Long sessionActivityId;
        private String activityName;
        private Integer durationMinutes;
        private Integer activityOrder;
        private String note;
<<<<<<< HEAD
        private Boolean isCompleted; 
=======
        private Boolean isCompleted;
>>>>>>> 544075a (Upload study sessions, and activities based and provide activities from the recently inserted sessions ID)
    }

    @Data
    public static class Response {
        private Long sessionActivityId;
        private Long sessionId;
        private String activityName;
        private Integer durationMinutes;
        private Integer activityOrder;
        private String note;
        private Boolean isCompleted;
    }
}