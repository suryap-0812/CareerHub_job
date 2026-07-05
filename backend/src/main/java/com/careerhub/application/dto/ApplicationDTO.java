package com.careerhub.application.dto;

import com.careerhub.job.dto.JobDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

/**
 * Application DTO for Kanban Tracker
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApplicationDTO {
    private Long id;
    private JobDTO job;
    private String status;
    private String notes;
    private OffsetDateTime appliedAt;
    private OffsetDateTime interviewDate;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
