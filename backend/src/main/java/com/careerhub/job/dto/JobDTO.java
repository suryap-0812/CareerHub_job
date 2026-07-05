package com.careerhub.job.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * Job DTO — what the frontend receives.
 * 
 * SYSTEM DESIGN NOTE:
 * This is intentionally different from the Job entity:
 * - Company is embedded as CompanySummary (not a full Company object)
 * - No internal fields (sourceId, fingerprintHash, searchVector)
 * - Salary as Number (not BigDecimal) for JSON compatibility
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class JobDTO {
    private Long id;
    private String title;
    private CompanySummary company;
    private String description;
    private String requirements;
    private String location;
    private String employmentType;
    private String workMode;
    private Integer experienceMin;
    private Integer experienceMax;
    private BigDecimal salaryMin;
    private BigDecimal salaryMax;
    private String salaryCurrency;
    private String[] skills;
    private String sourceUrl;
    private String status;
    private String postedAt;
    private String deadline;
    private String createdAt;
    private String updatedAt;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class CompanySummary {
        private Long id;
        private String name;
        private String logoUrl;
    }
}
