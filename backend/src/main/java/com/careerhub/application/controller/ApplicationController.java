package com.careerhub.application.controller;

import com.careerhub.application.dto.ApplicationDTO;
import com.careerhub.application.dto.CreateApplicationRequest;
import com.careerhub.application.dto.UpdateApplicationRequest;
import com.careerhub.application.service.ApplicationService;
import com.careerhub.common.dto.ApiResponse;
import com.careerhub.common.exception.ResourceNotFoundException;
import com.careerhub.user.model.User;
import com.careerhub.user.repository.UserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Application Tracker Controller
 */
@RestController
@RequestMapping("/applications")
@RequiredArgsConstructor
public class ApplicationController {

    private final ApplicationService applicationService;
    private final UserRepository userRepository;

    /**
     * POST /api/applications
     * Add a job to application tracker.
     */
    @PostMapping
    public ResponseEntity<ApiResponse<ApplicationDTO>> createApplication(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody CreateApplicationRequest request) {
        
        User user = getUserByDetails(userDetails);
        ApplicationDTO dto = applicationService.createApplication(user.getId(), request);
        return ResponseEntity.ok(ApiResponse.success("Job added to tracker", dto));
    }

    /**
     * PUT /api/applications/{id}
     * Update application stage or notes.
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ApplicationDTO>> updateApplication(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id,
            @RequestBody UpdateApplicationRequest request) {
        
        User user = getUserByDetails(userDetails);
        ApplicationDTO dto = applicationService.updateApplication(user.getId(), id, request);
        return ResponseEntity.ok(ApiResponse.success("Tracker updated successfully", dto));
    }

    /**
     * DELETE /api/applications/{id}
     * Remove application from tracker.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteApplication(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id) {
        
        User user = getUserByDetails(userDetails);
        applicationService.deleteApplication(user.getId(), id);
        return ResponseEntity.ok(ApiResponse.success("Application removed from tracker", null));
    }

    /**
     * GET /api/applications
     * List all applications for the logged-in user.
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<ApplicationDTO>>> getApplications(
            @AuthenticationPrincipal UserDetails userDetails) {
        
        User user = getUserByDetails(userDetails);
        List<ApplicationDTO> list = applicationService.getApplications(user.getId());
        return ResponseEntity.ok(ApiResponse.success(list));
    }

    private User getUserByDetails(UserDetails userDetails) {
        return userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", userDetails.getUsername()));
    }
}
