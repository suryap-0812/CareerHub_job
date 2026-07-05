package com.careerhub.history.model;

import com.careerhub.job.model.Job;
import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;

/**
 * Job History Entity — Change Tracking
 * 
 * SYSTEM DESIGN NOTE:
 * Every time a scraper detects a change in an existing job,
 * a new JobHistory record is created with:
 * - Which field changed (e.g., "salary_max", "deadline", "status")
 * - Old value and new value
 * - When the change was detected
 * 
 * This creates an audit trail that enables:
 * 1. "This job's salary was increased 3 days ago"
 * 2. "The deadline was extended by 2 weeks"
 * 3. "This company frequently updates listings" (active hiring signal)
 */
@Entity
@Table(name = "job_history")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "job_id", nullable = false)
    private Job job;

    @Column(name = "field_changed", nullable = false, length = 100)
    private String fieldChanged;

    @Column(name = "old_value", columnDefinition = "text")
    private String oldValue;

    @Column(name = "new_value", columnDefinition = "text")
    private String newValue;

    @Column(name = "detected_at", nullable = false)
    private OffsetDateTime detectedAt;

    @PrePersist
    protected void onCreate() {
        if (detectedAt == null) detectedAt = OffsetDateTime.now();
    }
}
