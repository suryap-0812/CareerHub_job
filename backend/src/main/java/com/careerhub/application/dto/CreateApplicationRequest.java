package com.careerhub.application.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateApplicationRequest {
    @NotNull(message = "Job ID is required")
    private Long jobId;

    private String status = "WISHLIST";

    private String notes;
}
