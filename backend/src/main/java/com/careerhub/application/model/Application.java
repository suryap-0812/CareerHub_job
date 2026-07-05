package com.careerhub.application.model;

import com.careerhub.job.model.Job;
import com.careerhub.user.model.User;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcType;
import org.hibernate.dialect.PostgreSQLEnumJdbcType;

import java.time.OffsetDateTime;

/**
 * Application Entity
 * 
 * SYSTEM DESIGN NOTE:
 * This is the data behind the Kanban tracker board.
 * Each Application represents one user's progress with one job.
 * 
 * UNIQUE(user_id, job_id): One application per user per job.
 * This is a business rule — if a user is "tracking" a job,
 * they have exactly one record, and its status moves through the pipeline.
 */
@Entity
@Table(name = "applications")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Application {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "job_id", nullable = false)
    private Job job;

    @Enumerated(EnumType.STRING)
    @JdbcType(PostgreSQLEnumJdbcType.class)
    @Column(nullable = false)
    private ApplicationStatus status;

    @Column(columnDefinition = "text")
    private String notes;

    @Column(name = "applied_at")
    private OffsetDateTime appliedAt;

    @Column(name = "interview_date")
    private OffsetDateTime interviewDate;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) createdAt = OffsetDateTime.now();
        if (updatedAt == null) updatedAt = OffsetDateTime.now();
        if (status == null) status = ApplicationStatus.WISHLIST;
    }
}
