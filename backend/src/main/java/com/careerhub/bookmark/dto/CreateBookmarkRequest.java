package com.careerhub.bookmark.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateBookmarkRequest {
    @NotNull(message = "Job ID is required")
    private Long jobId;
    
    private String collectionName = "default";
}
