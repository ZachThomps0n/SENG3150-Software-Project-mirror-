package com.project.software_project.security;

// import org.springframework.context.annotation.Bean;
// import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    
    private final PasswordEncoder passEncoder;

    public AuthService(PasswordEncoder passwordEncoder) {
        this.passEncoder = passwordEncoder;
    }

    public String hashPassword(String password) {
        return passEncoder.encode(password);
    }

    public boolean verifyPassword(String enteredPassword, String storedPassword) {
        return passEncoder.matches(enteredPassword, storedPassword);
    }
}
