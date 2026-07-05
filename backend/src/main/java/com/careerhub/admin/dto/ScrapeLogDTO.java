package com.careerhub.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ScrapeLogDTO {
    private Long id;
    private Long sourceId;
    private String sourceName;
    private OffsetDateTime startedAt;
    private OffsetDateTime finishedAt;
    private String status;
    private Integer jobsFound;
    private Integer jobsNew;
    private Integer jobsUpdated;
    private Integer jobsUnchanged;
    private String errorMessage;
}
