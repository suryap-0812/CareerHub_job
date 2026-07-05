package com.careerhub.company.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

/**
 * Company DTO
 * 
 * SYSTEM DESIGN NOTE:
 * Data Transfer Object for Company. Exposes necessary fields for frontend consumption.
 * Includes activeJobsCount to present user-friendly hiring stats without requiring
 * client-side calculations or extra queries.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompanyDTO {
    private Long id;
    private String name;
    private String website;
    private String careerPageUrl;
    private String logoUrl;
    private String description;
    private String location;
    private String industry;
    private String companySize;
    private Long activeJobsCount;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
