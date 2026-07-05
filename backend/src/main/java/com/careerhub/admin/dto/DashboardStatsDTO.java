package com.careerhub.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DashboardStatsDTO {
    private long totalJobs;
    private long activeJobs;
    private long totalCompanies;
    private long totalUsers;
    private long totalSources;
    private long activeSources;
    private List<ScrapeLogDTO> recentScrapes;
}
