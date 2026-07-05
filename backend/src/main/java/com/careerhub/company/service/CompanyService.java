package com.careerhub.company.service;

import com.careerhub.common.dto.PagedResponse;
import com.careerhub.common.exception.ResourceNotFoundException;
import com.careerhub.company.dto.CompanyDTO;
import com.careerhub.company.model.Company;
import com.careerhub.company.repository.CompanyRepository;
import com.careerhub.job.model.JobStatus;
import com.careerhub.job.repository.JobRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Company Service
 * 
 * SYSTEM DESIGN NOTE:
 * Encapsulates company logic and integrates with JobRepository to get live 
 * hiring stats (active jobs count).
 */
@Service
@RequiredArgsConstructor
public class CompanyService {

    private final CompanyRepository companyRepository;
    private final JobRepository jobRepository;

    /**
     * Get paginated list of companies, optionally filtered by a search keyword.
     */
    @Transactional(readOnly = true)
    public PagedResponse<CompanyDTO> getCompanies(int page, int size, String search) {
        // Cap page size to prevent abuse
        int limit = Math.min(size, 50);
        Pageable pageable = PageRequest.of(page, limit, Sort.by("name").ascending());

        Page<Company> companyPage;
        if (search != null && !search.trim().isEmpty()) {
            companyPage = companyRepository.searchByName(search.trim(), pageable);
        } else {
            companyPage = companyRepository.findAll(pageable);
        }

        Page<CompanyDTO> dtoPage = companyPage.map(this::convertToDTO);
        return PagedResponse.<CompanyDTO>builder()
                .content(dtoPage.getContent())
                .page(dtoPage.getNumber())
                .size(dtoPage.getSize())
                .totalElements(dtoPage.getTotalElements())
                .totalPages(dtoPage.getTotalPages())
                .last(dtoPage.isLast())
                .build();
    }

    /**
     * Get details of a single company.
     */
    @Transactional(readOnly = true)
    public CompanyDTO getCompanyById(Long id) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company", "id", id));
        return convertToDTO(company);
    }

    /**
     * Convert Company entity to CompanyDTO, calculating active jobs count.
     */
    private CompanyDTO convertToDTO(Company company) {
        long activeJobsCount = jobRepository.countByCompanyIdAndStatus(company.getId(), JobStatus.ACTIVE);
        return CompanyDTO.builder()
                .id(company.getId())
                .name(company.getName())
                .website(company.getWebsite())
                .careerPageUrl(company.getCareerPageUrl())
                .logoUrl(company.getLogoUrl())
                .description(company.getDescription())
                .location(company.getLocation())
                .industry(company.getIndustry())
                .companySize(company.getCompanySize())
                .activeJobsCount(activeJobsCount)
                .createdAt(company.getCreatedAt())
                .updatedAt(company.getUpdatedAt())
                .build();
    }
}
