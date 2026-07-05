package com.careerhub.bookmark.model;

import com.careerhub.job.model.Job;
import com.careerhub.user.model.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;

/**
 * Bookmark Entity
 * 
 * SYSTEM DESIGN NOTE:
 * Implements BR-003: "Users cannot bookmark the same job twice"
 * via the UNIQUE constraint on (user_id, job_id) defined in the migration.
 * 
 * collection_name allows users to organize bookmarks into custom groups
 * (e.g., "Dream Companies", "Remote Jobs", "Summer Internships").
 */
@Entity
@Table(name = "bookmarks")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Bookmark {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "job_id", nullable = false)
    private Job job;

    @Column(name = "collection_name", length = 100)
    private String collectionName;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) createdAt = OffsetDateTime.now();
        if (collectionName == null) collectionName = "default";
    }
}
