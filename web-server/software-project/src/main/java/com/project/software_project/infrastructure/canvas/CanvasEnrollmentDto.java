package com.project.software_project.infrastructure.canvas;

import java.time.OffsetDateTime;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown =  true)
public class CanvasEnrollmentDto {
    private Long id;

    @JsonProperty("course_id")
    private Long courseId;

    @JsonProperty("user_id")
    private Long user_id;
    
    @JsonProperty("type")
    private String type;

    @JsonProperty("user")
    private CanvasUserInnerDto user;

    @JsonProperty("enrollment_state")
    private String enrollment_state;

    @JsonProperty("created_at")
    private OffsetDateTime createdAt;

    @JsonProperty("updated_at")
    private OffsetDateTime updatedAt;

    @Data
    public static class CanvasUserInnerDto {
        @JsonProperty("email")
        private String email;

        @JsonProperty("name")
        private String name;
    }
}
