package com.example.taskapi.controller;

import com.example.taskapi.config.JwtUtil;
import com.example.taskapi.model.LoginRequest;
import com.example.taskapi.model.LoginResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * POST /api/auth/login  →  Public endpoint — returns a JWT on valid credentials.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    // Hard-coded demo users — in production, replace with a UserDetailsService + DB lookup
    private static final Map<String, String> USERS = Map.of(
            "admin", "password123",
            "user",  "secret"
    );

    private final JwtUtil jwtUtil;

    public AuthController(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        String storedPassword = USERS.get(request.getUsername());

        if (storedPassword == null || !storedPassword.equals(request.getPassword())) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid username or password"));
        }

        String token = jwtUtil.generateToken(request.getUsername());

        return ResponseEntity.ok(
                new LoginResponse(token, request.getUsername(), "Login successful"));
    }
}
