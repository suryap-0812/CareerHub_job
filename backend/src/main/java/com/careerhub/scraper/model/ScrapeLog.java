package com.careerhub.scraper.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;

/**
 * Scrape Log Entity
 * 
 * SYSTEM DESIGN NOTE:
 * Execution audit trail for every synchronization run.
 * Admins use this to monitor scraper health:
 * - "Internshala scraper failed 3 times today" → investigate
 * - "Indeed scraper found 150 new jobs" → healthy
 * - "Naukri scraper is taking 10 minutes" → performance issue
 */
@Entity
@Table(name = "scrape_logs")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScrapeLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "source_id", nullable = false)
    private Long sourceId;

    @Column(name = "started_at", nullable = false)
    private OffsetDateTime startedAt;

    @Column(name = "finished_at")
    private OffsetDateTime finishedAt;

    @Column(nullable = false, length = 50)
    private String status;

    @Column(name = "jobs_found")
    private Integer jobsFound;

    @Column(name = "jobs_new")
    private Integer jobsNew;

    @Column(name = "jobs_updated")
    private Integer jobsUpdated;

    @Column(name = "jobs_unchanged")
    private Integer jobsUnchanged;

    @Column(name = "error_message", columnDefinition = "text")
    private String errorMessage;

    @Column(columnDefinition = "jsonb")
    private String metadata;

    @PrePersist
    protected void onCreate() {
        if (startedAt == null) startedAt = OffsetDateTime.now();
        if (status == null) status = "RUNNING";
        if (jobsFound == null) jobsFound = 0;
        if (jobsNew == null) jobsNew = 0;
        if (jobsUpdated == null) jobsUpdated = 0;
        if (jobsUnchanged == null) jobsUnchanged = 0;
        if (metadata == null) metadata = "{}";
    }
}
