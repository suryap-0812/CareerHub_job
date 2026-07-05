package com.careerhub.application.dto;

import lombok.Data;

import java.time.OffsetDateTime;

@Data
public class UpdateApplicationRequest {
    private String status;
    private String notes;
    private OffsetDateTime interviewDate;
}
