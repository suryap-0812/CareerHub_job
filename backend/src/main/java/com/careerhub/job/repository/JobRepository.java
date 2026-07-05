package com.careerhub.job.repository;

import com.careerhub.job.model.EmploymentType;
import com.careerhub.job.model.Job;
import com.careerhub.job.model.JobStatus;
import com.careerhub.job.model.WorkMode;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * Job Repository
 * 
 * SYSTEM DESIGN NOTE:
 * This contains the most complex query in the system — the job search.
 * 
 * The searchJobs query uses:
 * 1. PostgreSQL full-text search (to_tsquery + search_vector)
 * 2. Multiple optional filters (each can be null)
 * 3. Native SQL (not JPQL) because tsvector isn't supported in JPQL
 * 
 * The COALESCE / CASE pattern handles optional parameters:
 *   (:keyword IS NULL OR search_vector @@ to_tsquery(:keyword))
 * If keyword is null, the condition is always true → no filtering.
 * If keyword is set, it matches against the full-text search index.
 */
@Repository
public interface JobRepository extends JpaRepository<Job, Long> {

    /**
     * Full-text search with multi-criteria filtering.
     * Uses PostgreSQL native query for tsvector support.
     */
    @Query(value = """
            SELECT j.* FROM jobs j
            WHERE j.status = CAST(:status AS job_status)
            AND (:keyword IS NULL OR j.search_vector @@ plainto_tsquery('english', :keyword))
            AND (CAST(:employmentType AS employment_type) IS NULL OR j.employment_type = CAST(:employmentType AS employment_type))
            AND (CAST(:workMode AS work_mode) IS NULL OR j.work_mode = CAST(:workMode AS work_mode))
            AND (:location IS NULL OR LOWER(j.location) LIKE LOWER(CONCAT('%', :location, '%')))
            AND (:minSalary IS NULL OR j.salary_min >= CAST(:minSalary AS DECIMAL))
            AND (:maxExperience IS NULL OR j.experience_min <= CAST(:maxExperience AS INTEGER))
            AND (:companyId IS NULL OR j.company_id = CAST(:companyId AS BIGINT))
            ORDER BY j.posted_at DESC NULLS LAST
            """,
            countQuery = """
            SELECT COUNT(*) FROM jobs j
            WHERE j.status = CAST(:status AS job_status)
            AND (:keyword IS NULL OR j.search_vector @@ plainto_tsquery('english', :keyword))
            AND (CAST(:employmentType AS employment_type) IS NULL OR j.employment_type = CAST(:employmentType AS employment_type))
            AND (CAST(:workMode AS work_mode) IS NULL OR j.work_mode = CAST(:workMode AS work_mode))
            AND (:location IS NULL OR LOWER(j.location) LIKE LOWER(CONCAT('%', :location, '%')))
            AND (:minSalary IS NULL OR j.salary_min >= CAST(:minSalary AS DECIMAL))
            AND (:maxExperience IS NULL OR j.experience_min <= CAST(:maxExperience AS INTEGER))
            AND (:companyId IS NULL OR j.company_id = CAST(:companyId AS BIGINT))
            """,
            nativeQuery = true)
    Page<Job> searchJobs(
            @Param("keyword") String keyword,
            @Param("employmentType") String employmentType,
            @Param("workMode") String workMode,
            @Param("location") String location,
            @Param("minSalary") BigDecimal minSalary,
            @Param("maxExperience") Integer maxExperience,
            @Param("companyId") Long companyId,
            @Param("status") String status,
            Pageable pageable);

    /**
     * Find a job by its deduplication fingerprint.
     * Used by the scraper to check if a job already exists.
     */
    Optional<Job> findByFingerprintHash(String fingerprintHash);

    /**
     * Count active jobs for a company (used in company profiles).
     */
    long countByCompanyIdAndStatus(Long companyId, JobStatus status);

    /**
     * Count total jobs by their active/inactive status.
     */
    long countByStatus(JobStatus status);
}
