package com.careerhub.job.model;

import com.careerhub.company.model.Company;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcType;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.dialect.PostgreSQLEnumJdbcType;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

/**
 * Job Entity
 * 
 * SYSTEM DESIGN NOTE:
 * This is the most important entity in CareerHub.
 * 
 * Key design decisions:
 * 
 * 1. @ManyToOne(company): Every job belongs to exactly one company (BR-001).
 *    FetchType.LAZY: Don't load company data unless explicitly accessed.
 *    This prevents N+1 queries when listing jobs.
 * 
 * 2. fingerprintHash: SHA-256 hash used for deduplication.
 *    Computed from: title + company_id + location.
 *    UNIQUE constraint in DB ensures no duplicates.
 * 
 * 3. skills as String[] (PostgreSQL TEXT[]): PostgreSQL native array type.
 *    Faster than a join table for read-heavy skill filtering.
 * 
 * 4. salaryMin/salaryMax as BigDecimal: Precise monetary values.
 *    Separate columns (not a range type) for simpler queries.
 * 
 * 5. searchVector is NOT mapped: It's maintained by a PostgreSQL trigger.
 *    We query it via native SQL in the repository.
 */
@Entity
@Table(name = "jobs")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Job {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 500)
    private String title;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @Column(columnDefinition = "text")
    private String description;

    @Column(columnDefinition = "text")
    private String requirements;

    @Column(length = 255)
    private String location;

    @Enumerated(EnumType.STRING)
    @JdbcType(PostgreSQLEnumJdbcType.class)
    @Column(name = "employment_type", nullable = false)
    private EmploymentType employmentType;

    @Enumerated(EnumType.STRING)
    @JdbcType(PostgreSQLEnumJdbcType.class)
    @Column(name = "work_mode")
    private WorkMode workMode;

    @Column(name = "experience_min")
    private Integer experienceMin;

    @Column(name = "experience_max")
    private Integer experienceMax;

    @Column(name = "salary_min", precision = 12, scale = 2)
    private BigDecimal salaryMin;

    @Column(name = "salary_max", precision = 12, scale = 2)
    private BigDecimal salaryMax;

    @Column(name = "salary_currency", length = 10)
    private String salaryCurrency;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "skills", columnDefinition = "text[]")
    private String[] skills;

    @Column(name = "source_url", nullable = false, length = 1000)
    private String sourceUrl;

    @Column(name = "source_job_id", length = 255)
    private String sourceJobId;

    @Column(name = "source_id")
    private Long sourceId;

    @Enumerated(EnumType.STRING)
    @JdbcType(PostgreSQLEnumJdbcType.class)
    @Column(nullable = false)
    private JobStatus status;

    @Column(name = "fingerprint_hash", nullable = false, unique = true, length = 64)
    private String fingerprintHash;

    @Column(name = "posted_at")
    private OffsetDateTime postedAt;

    @Column
    private OffsetDateTime deadline;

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
        if (status == null) status = JobStatus.ACTIVE;
        if (salaryCurrency == null) salaryCurrency = "INR";
        if (experienceMin == null) experienceMin = 0;
        if (metadata == null) metadata = "{}";
    }
}
