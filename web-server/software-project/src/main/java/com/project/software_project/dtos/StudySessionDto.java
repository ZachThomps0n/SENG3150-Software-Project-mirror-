package com.project.software_project.dtos;

<<<<<<< HEAD
import java.time.LocalDateTime;
=======
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
<<<<<<< HEAD
import java.util.List;
>>>>>>> 88f14f6 (Study session writting, matched DS with group with required additions (Course))
=======
>>>>>>> d968f80 (Code clean up and comments for key AI methods)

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
<<<<<<< HEAD
<<<<<<< HEAD
        private Long planId;
        private String title;
        private String status;
        private LocalDateTime startedAt;
        private LocalDateTime completedAt;
        private Integer totalMinutes;
=======
        private String name;
        private Long courseId;
        private String notes;
        private LocalDate sessionDate;
        private LocalTime startTime;
        private LocalTime endTime;
        private Integer durationMinutes;
        // private Integer focusMinutes;
        private Integer breakMinutes;
        // private List<String> subjects;
        // private Long templateSourceId;
        // private Boolean saveAsTemplate;
>>>>>>> 54e89e8 (Adjust study sessions to better suite our requirements and defintions, and save AI suggesstions into the DB)
=======
        private Long planId;
        private Long courseId;
        private String title;
        private String status;
        private LocalDateTime startedAt;
        private LocalDateTime completedAt;
        private Integer totalMinutes;
>>>>>>> 88f14f6 (Study session writting, matched DS with group with required additions (Course))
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
<<<<<<< HEAD
=======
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
>>>>>>> 88f14f6 (Study session writting, matched DS with group with required additions (Course))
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