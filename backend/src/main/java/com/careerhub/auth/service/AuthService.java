package com.careerhub.auth.service;

import com.careerhub.auth.dto.AuthResponse;
import com.careerhub.auth.dto.LoginRequest;
import com.careerhub.auth.dto.RegisterRequest;
import com.careerhub.auth.security.JwtTokenProvider;
import com.careerhub.user.model.Role;
import com.careerhub.user.model.User;
import com.careerhub.user.repository.UserRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Authentication Service
 * 
 * SYSTEM DESIGN NOTE:
 * This service encapsulates all authentication business logic:
 * 
 * Registration flow:
 * 1. Check if email already exists (prevent duplicates)
 * 2. Hash password with BCrypt (never store plaintext!)
 * 3. Create User entity with default role (USER)
 * 4. Generate JWT tokens
 * 5. Return tokens + user data
 * 
 * Login flow:
 * 1. Spring's AuthenticationManager verifies credentials
 *    (calls UserDetailsService → loads user → compares BCrypt hash)
 * 2. If valid → generate JWT tokens
 * 3. If invalid → BadCredentialsException (caught by GlobalExceptionHandler)
 * 
 * @Transactional ensures database operations are atomic.
 * If token generation fails after user creation, the user insert is rolled back.
 */
@Service
@Transactional
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final AuthenticationManager authenticationManager;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtTokenProvider jwtTokenProvider,
            AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
        this.authenticationManager = authenticationManager;
    }

    /**
     * Register a new user.
     */
    public AuthResponse register(RegisterRequest request) {
        // Check for duplicate email
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("An account with this email already exists");
        }

        // Create user with hashed password
        User user = User.builder()
                .email(request.getEmail().toLowerCase().trim())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName().trim())
                .role(Role.USER)
                .isActive(true)
                .preferences("{}")
                .build();

        user = userRepository.save(user);

        // Generate tokens
        return buildAuthResponse(user);
    }

    /**
     * Authenticate a user and return tokens.
     */
    public AuthResponse login(LoginRequest request) {
        // Spring Security's AuthenticationManager handles credential validation
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail().toLowerCase().trim(),
                        request.getPassword()
                )
        );

        // If we reach here, credentials are valid
        User user = userRepository.findByEmail(request.getEmail().toLowerCase().trim())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        return buildAuthResponse(user);
    }

    /**
     * Refresh an expired access token using a valid refresh token.
     */
    public AuthResponse refresh(String refreshToken) {
        if (!jwtTokenProvider.validateToken(refreshToken)) {
            throw new IllegalArgumentException("Invalid or expired refresh token");
        }

        Long userId = jwtTokenProvider.getUserIdFromToken(refreshToken);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        return buildAuthResponse(user);
    }

    /**
     * Build the auth response with tokens and user data.
     * Private helper to avoid duplication across register/login/refresh.
     */
    private AuthResponse buildAuthResponse(User user) {
        String token = jwtTokenProvider.generateToken(
                user.getId(), user.getEmail(), user.getRole().name());
        String refreshToken = jwtTokenProvider.generateRefreshToken(user.getId());

        return AuthResponse.builder()
                .token(token)
                .refreshToken(refreshToken)
                .user(AuthResponse.UserDTO.builder()
                        .id(user.getId())
                        .email(user.getEmail())
                        .fullName(user.getFullName())
                        .role(user.getRole().name())
                        .avatarUrl(user.getAvatarUrl())
                        .createdAt(user.getCreatedAt() != null ? user.getCreatedAt().toString() : null)
                        .build())
                .build();
    }
}
