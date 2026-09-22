package com.project.software_project.dtos;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReflectionRequest {
    @NotNull
    private Long userId;

    @NotNull
    @Min(1)
    @Max(5)
    private Integer focusRating;

    @NotBlank
    private String energyLevel;

    private String workedWell;
    private String improveNext;
    private String notes;
}