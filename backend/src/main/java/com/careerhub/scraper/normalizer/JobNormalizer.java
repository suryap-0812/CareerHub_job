package com.careerhub.scraper.normalizer;

import com.careerhub.company.model.Company;
import com.careerhub.company.repository.CompanyRepository;
import com.careerhub.job.model.EmploymentType;
import com.careerhub.job.model.Job;
import com.careerhub.job.model.JobStatus;
import com.careerhub.job.model.WorkMode;
import com.careerhub.scraper.dto.ScrapeResultDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;

@Component
@RequiredArgsConstructor
@Slf4j
public class JobNormalizer {

    private final CompanyRepository companyRepository;

    /**
     * Normalize a ScrapeResultDTO into a Job entity.
     * Looks up or registers the referenced company by name.
     */
    public Job normalize(ScrapeResultDTO dto, Long sourceId) {
        // Resolve company
        Company company = companyRepository.findByNameIgnoreCase(dto.getCompanyName())
                .orElseGet(() -> {
                    log.info("Company '{}' not found, creating a new directory entry.", dto.getCompanyName());
                    Company newCompany = Company.builder()
                            .name(dto.getCompanyName())
                            .description("Profile created automatically from aggregated job listings.")
                            .location(dto.getLocation())
                            .createdAt(OffsetDateTime.now())
                            .updatedAt(OffsetDateTime.now())
                            .metadata("{}")
                            .build();
                    return companyRepository.save(newCompany);
                });

        // Parse enums gracefully
        EmploymentType empType = EmploymentType.FULL_TIME;
        if (dto.getEmploymentType() != null) {
            try {
                empType = EmploymentType.valueOf(dto.getEmploymentType().toUpperCase());
            } catch (IllegalArgumentException e) {
                log.warn("Invalid employment type '{}', falling back to FULL_TIME", dto.getEmploymentType());
            }
        }

        WorkMode workMode = WorkMode.ONSITE;
        if (dto.getWorkMode() != null) {
            try {
                workMode = WorkMode.valueOf(dto.getWorkMode().toUpperCase());
            } catch (IllegalArgumentException e) {
                log.warn("Invalid work mode '{}', falling back to ONSITE", dto.getWorkMode());
            }
        }

        String[] skillsArr = dto.getSkills() != null 
                ? dto.getSkills().toArray(new String[0]) 
                : new String[0];

        return Job.builder()
                .title(dto.getTitle())
                .company(company)
                .description(dto.getDescription())
                .requirements(dto.getRequirements())
                .location(dto.getLocation())
                .employmentType(empType)
                .workMode(workMode)
                .experienceMin(dto.getExperienceMin() != null ? dto.getExperienceMin() : 0)
                .experienceMax(dto.getExperienceMax())
                .salaryMin(dto.getSalaryMin())
                .salaryMax(dto.getSalaryMax())
                .salaryCurrency(dto.getSalaryCurrency() != null ? dto.getSalaryCurrency() : "INR")
                .skills(skillsArr)
                .sourceUrl(dto.getSourceUrl())
                .sourceJobId(dto.getSourceJobId())
                .sourceId(sourceId)
                .status(JobStatus.ACTIVE)
                .postedAt(dto.getPostedAt() != null ? dto.getPostedAt() : OffsetDateTime.now())
                .deadline(dto.getDeadline())
                .metadata(dto.getMetadata() != null ? dto.getMetadata() : "{}")
                .createdAt(OffsetDateTime.now())
                .updatedAt(OffsetDateTime.now())
                .build();
    }
}
