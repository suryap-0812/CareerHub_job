package com.careerhub.auth.controller;

import com.careerhub.auth.dto.AuthResponse;
import com.careerhub.auth.dto.LoginRequest;
import com.careerhub.auth.dto.RegisterRequest;
import com.careerhub.auth.service.AuthService;
import com.careerhub.common.dto.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Authentication Controller
 * 
 * SYSTEM DESIGN NOTE:
 * These are the entry points for user authentication.
 * All endpoints are public (see SecurityConfig.java).
 * 
 * Path mapping: /api/auth/** (context-path /api + @RequestMapping /auth)
 * 
 * @Valid triggers Jakarta Bean Validation on request DTOs.
 * If validation fails, GlobalExceptionHandler returns 400 with field errors.
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * POST /api/auth/register
     * Create a new user account and return JWT tokens.
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(
            @Valid @RequestBody RegisterRequest request) {
        AuthResponse response = authService.register(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Registration successful", response));
    }

    /**
     * POST /api/auth/login
     * Authenticate with email + password and return JWT tokens.
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(
            @Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(ApiResponse.success("Login successful", response));
    }

    /**
     * POST /api/auth/refresh
     * Exchange a valid refresh token for new access + refresh tokens.
     */
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthResponse>> refresh(
            @RequestBody Map<String, String> request) {
        String refreshToken = request.get("refreshToken");
        AuthResponse response = authService.refresh(refreshToken);
        return ResponseEntity.ok(ApiResponse.success("Token refreshed", response));
    }
}
