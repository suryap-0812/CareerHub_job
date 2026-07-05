package com.careerhub.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.Arrays;
import java.util.List;

/**
 * CORS Configuration
 * 
 * SYSTEM DESIGN NOTE:
 * CORS (Cross-Origin Resource Sharing) is required because:
 * - Frontend runs on localhost:5173 (Vite dev server)
 * - Backend runs on localhost:8080 (Spring Boot)
 * 
 * Browsers block cross-origin requests by default (Same-Origin Policy).
 * This config tells the browser: "Yes, localhost:5173 is allowed to call localhost:8080".
 * 
 * In production:
 * - Frontend on Vercel: https://careerhub.vercel.app
 * - Backend on Render: https://careerhub-api.onrender.com
 * We'd update the allowed origins accordingly.
 */
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins(
                    "http://localhost:5173",
                    "http://localhost:3000"
                )
                .allowedMethods("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600); // Cache preflight for 1 hour
    }
}
