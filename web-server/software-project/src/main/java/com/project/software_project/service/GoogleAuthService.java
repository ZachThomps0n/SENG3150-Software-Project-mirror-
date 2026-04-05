package com.project.software_project.service;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.Collections;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.project.software_project.dtos.AuthResponse;
import com.project.software_project.entities.User;
import com.project.software_project.entities.User_info;
import com.project.software_project.repositories.UserRepository;

@Service
public class GoogleAuthService {

    private final UserRepository userRepository;

    private final JwtService jwtService;

    @Value("${google.client.id}")
    private String googleClientId;

    public GoogleAuthService(UserRepository userRepository, JwtService jwtService) {
        this.userRepository = userRepository;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse loginWithGoogle(String credential) throws GeneralSecurityException, IOException {
        GoogleIdToken.Payload payload = verifyGoogleToken(credential);

        String googleSub = payload.getSubject();
        String email = payload.getEmail();
        String firstName = (String) payload.get("given_name");
        String lastName = (String) payload.get("family_name");

        Optional<User> existingUser = userRepository.findByGoogleSub(googleSub);

        User user;
        String message;

        if (existingUser.isPresent()) {
            user = existingUser.get();

            if (user.getUserInfo() != null) {
                user.getUserInfo().setEmail(email);
                user.getUserInfo().setFirstName(firstName != null ? firstName : "");
                user.getUserInfo().setLastName(lastName);
            }

            message = "Successfully signed in to StudyBuddy.";
        } else {
            user = User.builder()
                    .password(null)
                    .provider("GOOGLE")
                    .googleSub(googleSub)
                    .build();

            User_info userInfo = User_info.builder()
                    .user(user)
                    .email(email)
                    .firstName(firstName != null ? firstName : "")
                    .lastName(lastName)
                    .phoneNumber(null)
                    .build();

            user.setUserInfo(userInfo);

            message = "Welcome to StudyBuddy. Your account has been created successfully.";
        }

        User savedUser = userRepository.save(user);

        return AuthResponse.builder()
                .userId(savedUser.getUserId())
                .firstName(savedUser.getUserInfo() != null ? savedUser.getUserInfo().getFirstName() : "")
                .lastName(savedUser.getUserInfo() != null ? savedUser.getUserInfo().getLastName() : "")
                .email(savedUser.getUserInfo() != null ? savedUser.getUserInfo().getEmail() : "")
                .token(jwtService.generateToken(savedUser.getUserId()))
                .message(message)
                .build();
    }

    private GoogleIdToken.Payload verifyGoogleToken(String credential)
            throws GeneralSecurityException, IOException {

        GoogleIdTokenVerifier verifier = new GoogleIdTokenVerifier.Builder(
                new NetHttpTransport(),
                GsonFactory.getDefaultInstance())
                .setAudience(Collections.singletonList(googleClientId))
                .build();

        GoogleIdToken idToken = verifier.verify(credential);

        if (idToken == null) {
            throw new GeneralSecurityException("Invalid Google ID token.");
        }

        return idToken.getPayload();
    }
}