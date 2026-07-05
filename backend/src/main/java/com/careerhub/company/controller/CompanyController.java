package com.careerhub.company.controller;

import com.careerhub.common.dto.ApiResponse;
import com.careerhub.common.dto.PagedResponse;
import com.careerhub.company.dto.CompanyDTO;
import com.careerhub.company.service.CompanyService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Company Controller
 * 
 * SYSTEM DESIGN NOTE:
 * Endpoints for companies are public, allowing anyone to view company directory 
 * and profiles.
 */
@RestController
@RequestMapping("/companies")
@RequiredArgsConstructor
public class CompanyController {

    private final CompanyService companyService;

    /**
     * GET /api/companies
     * Get paginated companies, with optional search filter.
     */
    @GetMapping
    public ResponseEntity<PagedResponse<CompanyDTO>> getCompanies(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        
        PagedResponse<CompanyDTO> response = companyService.getCompanies(page, size, search);
        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/companies/{id}
     * Get company profile.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CompanyDTO>> getCompany(@PathVariable Long id) {
        CompanyDTO company = companyService.getCompanyById(id);
        return ResponseEntity.ok(ApiResponse.success(company));
    }
}
