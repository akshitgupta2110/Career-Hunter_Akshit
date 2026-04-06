package com.example.demo.controller;

import com.example.demo.model.User;
import com.example.demo.service.AuthService;
import com.example.demo.dto.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001", "http://localhost:5173"})
public class AuthController {

    @Autowired
    private AuthService authService;

    /**
     * Signup endpoint
     */
    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody SignupRequest request) {
        try {
            // Validate input
            if (request.getEmail() == null || request.getEmail().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(new ErrorResponse("Email is required"));
            }
            if (request.getPassword() == null || request.getPassword().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(new ErrorResponse("Password is required"));
            }
            if (request.getName() == null || request.getName().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(new ErrorResponse("Name is required"));
            }

            // Signup user
            User user = authService.signup(request.getName(), request.getEmail(), request.getPassword());
            String token = authService.generateToken(user);
            UserResponse userResponse = authService.convertToResponse(user);

            return ResponseEntity.ok(new AuthResponse(userResponse, token, "Signup successful"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        }
    }

    /**
     * Login endpoint
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        try {
            // Validate input
            if (request.getEmail() == null || request.getEmail().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(new ErrorResponse("Email is required"));
            }
            if (request.getPassword() == null || request.getPassword().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(new ErrorResponse("Password is required"));
            }

            // Login user
            User user = authService.login(request.getEmail(), request.getPassword());
            String token = authService.generateToken(user);
            UserResponse userResponse = authService.convertToResponse(user);

            return ResponseEntity.ok(new AuthResponse(userResponse, token, "Login successful"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        }
    }

    /**
     * Connect LinkedIn account
     */
    @PostMapping("/connect-linkedin")
    public ResponseEntity<?> connectLinkedIn(
        @RequestHeader(value = "Authorization", required = false) String authHeader,
        @RequestBody AccountBindingRequest request) {
        try {
            // Extract user ID from token (simplified)
            Long userId = extractUserIdFromToken(authHeader);
            if (userId == null) {
                return ResponseEntity.badRequest().body(new ErrorResponse("Unauthorized"));
            }

            // Validate LinkedIn URL
            if (request.getLinkedinUrl() == null || request.getLinkedinUrl().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(new ErrorResponse("LinkedIn URL is required"));
            }

            // Connect LinkedIn
            User user = authService.connectLinkedIn(userId, request.getLinkedinUrl());
            UserResponse userResponse = authService.convertToResponse(user);

            return ResponseEntity.ok(new AuthResponse(userResponse, "", "LinkedIn connected successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        }
    }

    /**
     * Connect Naukri account
     */
    @PostMapping("/connect-naukri")
    public ResponseEntity<?> connectNaukri(
        @RequestHeader(value = "Authorization", required = false) String authHeader,
        @RequestBody AccountBindingRequest request) {
        try {
            // Extract user ID from token (simplified)
            Long userId = extractUserIdFromToken(authHeader);
            if (userId == null) {
                return ResponseEntity.badRequest().body(new ErrorResponse("Unauthorized"));
            }

            // Validate Naukri URL
            if (request.getNaukriUrl() == null || request.getNaukriUrl().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(new ErrorResponse("Naukri URL is required"));
            }

            // Connect Naukri
            User user = authService.connectNaukri(userId, request.getNaukriUrl());
            UserResponse userResponse = authService.convertToResponse(user);

            return ResponseEntity.ok(new AuthResponse(userResponse, "", "Naukri connected successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        }
    }

    /**
     * Get current user info
     */
    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(
        @RequestHeader(value = "Authorization", required = false) String authHeader) {
        try {
            Long userId = extractUserIdFromToken(authHeader);
            if (userId == null) {
                return ResponseEntity.badRequest().body(new ErrorResponse("Unauthorized"));
            }

            User user = authService.getUserById(userId);
            UserResponse userResponse = authService.convertToResponse(user);

            return ResponseEntity.ok(userResponse);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        }
    }

    /**
     * Helper method to extract user ID from Authorization header
     * Format: "Bearer <token>" where token is "userId:randomUUID"
     */
    private Long extractUserIdFromToken(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return null;
        }

        try {
            String token = authHeader.substring(7);
            String userId = token.split(":")[0];
            return Long.parseLong(userId);
        } catch (Exception e) {
            return null;
        }
    }
}
