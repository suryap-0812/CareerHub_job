package com.careerhub.job.controller;

import com.careerhub.common.dto.ApiResponse;
import com.careerhub.common.dto.PagedResponse;
import com.careerhub.job.dto.JobDTO;
import com.careerhub.job.service.JobService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

/**
 * Job Controller
 * 
 * SYSTEM DESIGN NOTE:
 * GET endpoints are public (see SecurityConfig).
 * Users can browse jobs without logging in.
 * 
 * The search endpoint accepts all filter parameters as query params.
 * Example: GET /api/jobs?keyword=java&employmentType=INTERNSHIP&location=Bangalore&page=0&size=12
 */
@RestController
@RequestMapping("/jobs")
public class JobController {

    private final JobService jobService;

    public JobController(JobService jobService) {
        this.jobService = jobService;
    }

    /**
     * GET /api/jobs
     * Search and filter jobs with pagination.
     */
    @GetMapping
    public ResponseEntity<PagedResponse<JobDTO>> searchJobs(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String employmentType,
            @RequestParam(required = false) String workMode,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) BigDecimal minSalary,
            @RequestParam(required = false) Integer maxExperience,
            @RequestParam(required = false) Long companyId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {

        PagedResponse<JobDTO> response = jobService.searchJobs(
                keyword, employmentType, workMode, location,
                minSalary, maxExperience, companyId, page, size);
        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/jobs/{id}
     * Get detailed job information.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<JobDTO>> getJob(@PathVariable Long id) {
        JobDTO job = jobService.getJob(id);
        return ResponseEntity.ok(ApiResponse.success(job));
    }
}
