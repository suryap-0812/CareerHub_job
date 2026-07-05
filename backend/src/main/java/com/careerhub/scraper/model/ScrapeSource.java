package com.careerhub.scraper.model;

import jakarta.persistence.*;
import lombok.*;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.OffsetDateTime;

/**
 * Scrape Source Entity
 * 
 * SYSTEM DESIGN NOTE:
 * Registry of configured data sources.
 * Each source has:
 * - A scraper_type (maps to a Java class via Strategy pattern)
 * - A cron schedule (when to run)
 * - Config as JSONB (source-specific settings like URL patterns, pagination limits)
 */
@Entity
@Table(name = "scrape_sources")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScrapeSource {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 255)
    private String name;

    @Column(name = "base_url", nullable = false, length = 500)
    private String baseUrl;

    @Column(name = "scraper_type", nullable = false, length = 100)
    private String scraperType;

    @Column(name = "schedule_cron", length = 100)
    private String scheduleCron;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private String config;

    @Column(name = "last_synced_at")
    private OffsetDateTime lastSyncedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) createdAt = OffsetDateTime.now();
        if (updatedAt == null) updatedAt = OffsetDateTime.now();
        if (isActive == null) isActive = true;
        if (config == null) config = "{}";
    }
}
