package com.careerhub.scraper.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ScrapeResultDTO {
    private String title;
    private String companyName;
    private String description;
    private String requirements;
    private String location;
    private String employmentType; // maps to EmploymentType enum
    private String workMode;       // maps to WorkMode enum
    private Integer experienceMin;
    private Integer experienceMax;
    private BigDecimal salaryMin;
    private BigDecimal salaryMax;
    private String salaryCurrency;
    private List<String> skills;
    private String sourceUrl;
    private String sourceJobId;
    private OffsetDateTime postedAt;
    private OffsetDateTime deadline;
    private String metadata;
}
