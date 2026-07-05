package com.careerhub.application.service;

import com.careerhub.application.dto.ApplicationDTO;
import com.careerhub.application.dto.CreateApplicationRequest;
import com.careerhub.application.dto.UpdateApplicationRequest;
import com.careerhub.application.model.Application;
import com.careerhub.application.model.ApplicationStatus;
import com.careerhub.application.repository.ApplicationRepository;
import com.careerhub.common.exception.ResourceNotFoundException;
import com.careerhub.job.model.Job;
import com.careerhub.job.repository.JobRepository;
import com.careerhub.job.service.JobService;
import com.careerhub.user.model.User;
import com.careerhub.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

/**
 * Application Tracker Service
 */
@Service
@RequiredArgsConstructor
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final JobRepository jobRepository;
    private final UserRepository userRepository;
    private final JobService jobService;

    /**
     * Create an application tracking card.
     */
    @Transactional
    public ApplicationDTO createApplication(Long userId, CreateApplicationRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        Job job = jobRepository.findById(request.getJobId())
                .orElseThrow(() -> new ResourceNotFoundException("Job", "id", request.getJobId()));

        // Check if application tracking already exists
        if (applicationRepository.existsByUserIdAndJobId(userId, request.getJobId())) {
            throw new IllegalStateException("You are already tracking an application for this job");
        }

        ApplicationStatus status;
        try {
            status = ApplicationStatus.valueOf(request.getStatus().toUpperCase());
        } catch (IllegalArgumentException e) {
            status = ApplicationStatus.WISHLIST;
        }

        OffsetDateTime appliedAt = null;
        if (status == ApplicationStatus.APPLIED) {
            appliedAt = OffsetDateTime.now();
        }

        Application application = Application.builder()
                .user(user)
                .job(job)
                .status(status)
                .notes(request.getNotes())
                .appliedAt(appliedAt)
                .build();

        Application saved = applicationRepository.save(application);
        return convertToDTO(saved);
    }

    /**
     * Update application status, notes, or interview date.
     */
    @Transactional
    public ApplicationDTO updateApplication(Long userId, Long applicationId, UpdateApplicationRequest request) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application", "id", applicationId));

        if (!application.getUser().getId().equals(userId)) {
            throw new IllegalStateException("You do not own this application record");
        }

        if (request.getStatus() != null) {
            ApplicationStatus oldStatus = application.getStatus();
            ApplicationStatus newStatus = ApplicationStatus.valueOf(request.getStatus().toUpperCase());
            application.setStatus(newStatus);

            // Auto-populate appliedAt if changing status to APPLIED for the first time
            if (newStatus == ApplicationStatus.APPLIED && oldStatus != ApplicationStatus.APPLIED && application.getAppliedAt() == null) {
                application.setAppliedAt(OffsetDateTime.now());
            }
        }

        if (request.getNotes() != null) {
            application.setNotes(request.getNotes());
        }

        if (request.getInterviewDate() != null) {
            application.setInterviewDate(request.getInterviewDate());
        }

        Application saved = applicationRepository.save(application);
        return convertToDTO(saved);
    }

    /**
     * Delete/Remove an application from tracking.
     */
    @Transactional
    public void deleteApplication(Long userId, Long applicationId) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application", "id", applicationId));

        if (!application.getUser().getId().equals(userId)) {
            throw new IllegalStateException("You do not own this application record");
        }

        applicationRepository.delete(application);
    }

    /**
     * Get all applications for a specific user.
     */
    @Transactional(readOnly = true)
    public List<ApplicationDTO> getApplications(Long userId) {
        List<Application> list = applicationRepository.findByUserId(userId);
        return list.stream().map(this::convertToDTO).toList();
    }

    private ApplicationDTO convertToDTO(Application application) {
        return ApplicationDTO.builder()
                .id(application.getId())
                .job(jobService.toDTO(application.getJob()))
                .status(application.getStatus().name())
                .notes(application.getNotes())
                .appliedAt(application.getAppliedAt())
                .interviewDate(application.getInterviewDate())
                .createdAt(application.getCreatedAt())
                .updatedAt(application.getUpdatedAt())
                .build();
    }
}
