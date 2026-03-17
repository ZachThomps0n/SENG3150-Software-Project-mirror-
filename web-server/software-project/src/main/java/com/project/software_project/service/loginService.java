package com.project.software_project.service;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;


import com.project.software_project.dtos.LoginRequest;
import com.project.software_project.dtos.SignupRequest;

import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;


@Service
@AllArgsConstructor
public class LoginService {

    @Autowired
    private UserService userService;

    public ResponseEntity<?> login(LoginRequest request, HttpServletResponse response) {
        String email = request.getEmail();
        String password = request.getPassword();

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
