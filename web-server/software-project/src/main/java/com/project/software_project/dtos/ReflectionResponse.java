package com.project.software_project.dtos;

import java.time.LocalDateTime;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ReflectionResponse {
    private Long reflectionId;
    private Long userId;
    private Integer focusRating;
    private String energyLevel;
    private String workedWell;
    private String improveNext;
    private String notes;
    private LocalDateTime createdAt;
}