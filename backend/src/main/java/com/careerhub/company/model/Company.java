package com.careerhub.company.model;

import jakarta.persistence.*;
import lombok.*;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.OffsetDateTime;

/**
 * Company Entity
 * 
 * SYSTEM DESIGN NOTE:
 * Companies are the "parent" in the Company → Jobs relationship.
 * One company can have many job listings (1:N).
 * 
 * By separating companies from jobs, we:
 * 1. Avoid data duplication (company info stored once)
 * 2. Enable company profiles with aggregated hiring stats
 * 3. Allow searching/filtering by company
 */
@Entity
@Table(name = "companies")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Company {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255)
    private String name;

    @Column(length = 500)
    private String website;

    @Column(name = "career_page_url", length = 500)
    private String careerPageUrl;

    @Column(name = "logo_url", length = 500)
    private String logoUrl;

    @Column(columnDefinition = "text")
    private String description;

    @Column(length = 255)
    private String location;

    @Column(length = 255)
    private String industry;

    @Column(name = "company_size", length = 100)
    private String companySize;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private String metadata;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) createdAt = OffsetDateTime.now();
        if (updatedAt == null) updatedAt = OffsetDateTime.now();
        if (metadata == null) metadata = "{}";
    }
}
