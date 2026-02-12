package com.project.software_project.service;

import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;


import com.project.software_project.dtos.LoginRequest;
import com.project.software_project.dtos.SignupRequest;

import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;


@Service
@AllArgsConstructor
public class LoginService {

    private final UserService userService;

    public ResponseEntity<?> login(LoginRequest request, HttpServletResponse response) {
        String email = request.getEmail();
        String password = request.getPassword();
        System.out.println(email + "   " + password);
        boolean validLogin = userService.verifyLogin(email, password);

        if(validLogin) {
            //Pass the browser some tokens to be decided
            return ResponseEntity.ok("valid");
        } else { //Invalid login
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid login details");
        }
    }
    
    public ResponseEntity<?> signup(SignupRequest request, HttpServletResponse response) {
        return userService.signup(request, response);        
    }
}
