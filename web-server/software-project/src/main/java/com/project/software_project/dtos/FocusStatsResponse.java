package com.project.software_project.dtos;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class FocusStatsResponse {
    private Long totalSessions;
    private Double totalFocusMinutes;
    private Double averageFocusBlock;
}