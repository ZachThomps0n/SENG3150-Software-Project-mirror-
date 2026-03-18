package com.project.software_project.infrastructure.canvas;

import java.time.OffsetDateTime;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown =  true)
public class CanvasAssessmentsDto {
    private Long id;

    @JsonProperty("assignment_id")
    private Long assignmentId;

    @JsonProperty("title")
    private String title;
    
    @JsonProperty("due_at")
    private OffsetDateTime dueDate;

    @JsonProperty("unlock_at")
    private OffsetDateTime unlockAt;

    @JsonProperty("lock_at")
    private OffsetDateTime lockAt;

    @JsonProperty("grading_type")
    private String gradingType;

    @JsonProperty("points_possible")
    private Long pointsPossible;

    @JsonProperty("created_at")
    private OffsetDateTime createdAt;

    @JsonProperty("updated_at")
    private OffsetDateTime updatedAt;
}
