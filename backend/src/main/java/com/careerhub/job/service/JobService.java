package com.careerhub.job.service;

import com.careerhub.common.dto.PagedResponse;
import com.careerhub.common.exception.ResourceNotFoundException;
import com.careerhub.job.dto.JobDTO;
import com.careerhub.job.model.Job;
import com.careerhub.job.model.JobStatus;
import com.careerhub.job.repository.JobRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * Job Service
 * 
 * SYSTEM DESIGN NOTE:
 * This service layer sits between the controller and repository.
 * 
 * Responsibilities:
 * 1. Convert search parameters to repository query parameters
 * 2. Convert Job entities to JobDTOs (never expose entities directly!)
 * 3. Build paginated responses
 * 4. Handle business logic (e.g., only return ACTIVE jobs by default)
 * 
 * Why not expose entities directly?
 * - Entities contain JPA annotations, lazy-loaded proxies, internal fields
 * - DTOs are the API contract — decoupled from DB schema changes
 * - We control exactly what data leaves the server
 */
@Service
@Transactional(readOnly = true)
public class JobService {

    private final JobRepository jobRepository;

    public JobService(JobRepository jobRepository) {
        this.jobRepository = jobRepository;
    }

    /**
     * Search jobs with optional filters.
     * All parameters are nullable — null means "don't filter by this field".
     */
    public PagedResponse<JobDTO> searchJobs(
            String keyword,
            String employmentType,
            String workMode,
            String location,
            BigDecimal minSalary,
            Integer maxExperience,
            Long companyId,
            int page,
            int size) {

        Pageable pageable = PageRequest.of(page, Math.min(size, 50)); // Cap at 50 per page

        Page<Job> jobPage = jobRepository.searchJobs(
                keyword,
                employmentType,
                workMode,
                location,
                minSalary,
                maxExperience,
                companyId,
                JobStatus.ACTIVE.name(),
                pageable);

        return PagedResponse.<JobDTO>builder()
                .content(jobPage.getContent().stream().map(this::toDTO).toList())
                .page(jobPage.getNumber())
                .size(jobPage.getSize())
                .totalElements(jobPage.getTotalElements())
                .totalPages(jobPage.getTotalPages())
                .last(jobPage.isLast())
                .build();
    }

    /**
     * Get a single job by ID.
     */
    public JobDTO getJob(Long id) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job", "id", id));
        return toDTO(job);
    }

    /**
     * Convert Job entity to DTO.
     * This mapping ensures we never leak internal fields to the API.
     */
    public JobDTO toDTO(Job job) {
        return JobDTO.builder()
                .id(job.getId())
                .title(job.getTitle())
                .company(JobDTO.CompanySummary.builder()
                        .id(job.getCompany().getId())
                        .name(job.getCompany().getName())
                        .logoUrl(job.getCompany().getLogoUrl())
                        .build())
                .description(job.getDescription())
                .requirements(job.getRequirements())
                .location(job.getLocation())
                .employmentType(job.getEmploymentType().name())
                .workMode(job.getWorkMode() != null ? job.getWorkMode().name() : null)
                .experienceMin(job.getExperienceMin())
                .experienceMax(job.getExperienceMax())
                .salaryMin(job.getSalaryMin())
                .salaryMax(job.getSalaryMax())
                .salaryCurrency(job.getSalaryCurrency())
                .skills(job.getSkills())
                .sourceUrl(job.getSourceUrl())
                .status(job.getStatus().name())
                .postedAt(job.getPostedAt() != null ? job.getPostedAt().toString() : null)
                .deadline(job.getDeadline() != null ? job.getDeadline().toString() : null)
                .createdAt(job.getCreatedAt().toString())
                .updatedAt(job.getUpdatedAt().toString())
                .build();
    }
}
