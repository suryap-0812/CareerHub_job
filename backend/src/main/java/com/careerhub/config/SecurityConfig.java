package com.careerhub.config;

import com.careerhub.auth.security.JwtAuthFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Security Configuration
 * 
 * SYSTEM DESIGN NOTE:
 * This is where we configure HOW Spring Security works for our app.
 * 
 * Key decisions:
 * 1. STATELESS sessions: No server-side sessions. Every request is authenticated
 *    independently via JWT. This is critical for horizontal scaling.
 * 
 * 2. Endpoint access rules:
 *    - /auth/**: Public (login, register)
 *    - GET /jobs/**, GET /companies/**: Public (browse without login)
 *    - /admin/**: ADMIN role only
 *    - Everything else: Authenticated
 * 
 * 3. CSRF disabled: Not needed for stateless JWT APIs.
 *    CSRF protection is for cookie-based sessions where a malicious 
 *    site can forge requests using the browser's cookies.
 *    JWT tokens must be explicitly attached — no auto-injection risk.
 * 
 * 4. CORS enabled: Frontend (port 5173) and backend (port 8080) are different origins.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;

    public SecurityConfig(JwtAuthFilter jwtAuthFilter) {
        this.jwtAuthFilter = jwtAuthFilter;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // Disable CSRF (not needed for stateless JWT)
            .csrf(csrf -> csrf.disable())

            // Stateless session management
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS))

            // Authorization rules
            .authorizeHttpRequests(auth -> auth
                // Public endpoints
                .requestMatchers("/auth/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/jobs/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/companies/**").permitAll()
                .requestMatchers("/actuator/**").permitAll()
                
                // Admin-only endpoints
                .requestMatchers("/admin/**").hasRole("ADMIN")
                
                // Everything else requires authentication
                .anyRequest().authenticated()
            )

            // Add our JWT filter before Spring's default username/password filter
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * BCrypt password encoder.
     * Cost factor of 10 (default) — good balance of security and speed.
     * Each hash takes ~100ms to compute, making brute-force impractical.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * AuthenticationManager bean — needed by AuthService for login.
     */
    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }
}
