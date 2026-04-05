package com.project.software_project.security;

import java.io.IOException;
import java.util.List;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.project.software_project.service.JwtService;

import java.util.Collections;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {
    
    private final JwtService jwtService;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getServletPath();
        System.out.println("SHOULD NOT FILTER" + path);
        return path.equals("/api/login") || path.equals("/api/signup") || path.equals("/api/auth/google");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws ServletException, IOException {
            Collections.list(request.getHeaderNames()).forEach(headerName ->
        System.out.println("Header: " + headerName + " = " + request.getHeader(headerName))
    );
        
        String authHeader = request.getHeader("Authorization");
        System.out.println("Auth header: " + authHeader);
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            chain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7);
            System.out.println("Token: " + token);
    System.out.println("Is valid: " + jwtService.isValid(token));
        if (jwtService.isValid(token)) {
            Long userId = jwtService.extractUserId(token);
            System.out.println("User ID: " + userId);
            UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(userId, null, List.of());
            SecurityContextHolder.getContext().setAuthentication(auth);;
        }

        chain.doFilter(request, response);
    }
 
}
