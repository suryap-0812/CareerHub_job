package com.careerhub.bookmark.dto;

import com.careerhub.job.dto.JobDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

/**
 * Bookmark DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookmarkDTO {
    private Long id;
    private JobDTO job;
    private String collectionName;
    private OffsetDateTime createdAt;
}
