package com.project.software_project.dtos;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReflectionRequest {
    private Long userId;
    private Integer focusRating;
    private String energyLevel;
    private String workedWell;
    private String improveNext;
    private String notes;
}