package com.project.software_project.controllers;

import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.project.software_project.service.JwtService;

import lombok.RequiredArgsConstructor;

@RestController
@Profile("loadtest")
@RequiredArgsConstructor
public class LoadTestAuthController {
    private final JwtService jwtService;

    @PostMapping("/loadtest/token")
    public String token(@RequestParam Long userId) {
        System.out.println("Request tok" + userId);
        return jwtService.generateToken(userId);
    }
}
