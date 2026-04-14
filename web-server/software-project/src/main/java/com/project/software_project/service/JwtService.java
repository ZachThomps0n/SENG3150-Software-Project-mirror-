package com.project.software_project.service;

import org.springframework.stereotype.Service;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.io.Decoders;

import org.springframework.beans.factory.annotation.Value;

import javax.crypto.SecretKey;
import java.util.Date;

@Service
public class JwtService {
    
    @Value("${jwt.secret}")
    private String secret;

    private static final long EXPIRATION = 86400000; //24 hours

    public String generateToken(Long userID) {
        return Jwts.builder()
            .subject(String.valueOf(userID))
            .issuedAt(new Date())
            .expiration(new Date(System.currentTimeMillis() + EXPIRATION))
            .signWith(getKey())
            .compact();
    }

    public Long extractUserId(String token) {
        return Long.parseLong(Jwts.parser()
            .verifyWith(getKey())
            .build()
            .parseSignedClaims(token)    
            .getPayload()
            .getSubject()
        );
    }

    public boolean isValid(String token) {
        try {
            extractUserId(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private SecretKey getKey() {
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
    }

}
