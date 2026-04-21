package com.project.software_project.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.project.software_project.dtos.FocusStatsResponse;
import com.project.software_project.service.FocusService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/focus")
@RequiredArgsConstructor
public class FocusController {

    private final FocusService focusService;

    @GetMapping("/stats/{userId}")
    public ResponseEntity<FocusStatsResponse> getFocusStats(@PathVariable Long userId) {
        return ResponseEntity.ok(focusService.getFocusStats(userId));
    }
}