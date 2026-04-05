package com.project.software_project.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@AllArgsConstructor
@Builder
public class AuthResponse {
    private Long userId;
    private String firstName;
    private String lastName;
    private String email;
    private String token;
    private String message;
}