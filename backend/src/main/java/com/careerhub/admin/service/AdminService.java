package com.careerhub.admin.service;

import com.careerhub.admin.dto.DashboardStatsDTO;
import com.careerhub.admin.dto.ScrapeLogDTO;
import com.careerhub.company.repository.CompanyRepository;
import com.careerhub.job.model.JobStatus;
import com.careerhub.job.repository.JobRepository;
import com.careerhub.scraper.engine.ScraperEngine;
import com.careerhub.scraper.model.ScrapeLog;
import com.careerhub.scraper.model.ScrapeSource;
import com.careerhub.scraper.repository.ScrapeLogRepository;
import com.careerhub.scraper.repository.ScrapeSourceRepository;
import com.careerhub.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdminService {

    private final JobRepository jobRepository;
    private final CompanyRepository companyRepository;
    private final UserRepository userRepository;
    private final ScrapeSourceRepository scrapeSourceRepository;
    private final ScrapeLogRepository scrapeLogRepository;
    private final ScraperEngine scraperEngine;

    /**
     * Fetch high-level system dashboard stats.
     */
    @Transactional(readOnly = true)
    public DashboardStatsDTO getDashboardStats() {
        long totalJobs = jobRepository.count();
        long activeJobs = jobRepository.countByStatus(JobStatus.ACTIVE);
        long totalCompanies = companyRepository.count();
        long totalUsers = userRepository.count();
        long totalSources = scrapeSourceRepository.count();
        long activeSources = scrapeSourceRepository.countByIsActive(true);

        // Fetch 10 most recent scrapes
        Page<ScrapeLog> recentPage = scrapeLogRepository.findAllByOrderByStartedAtDesc(PageRequest.of(0, 10));
        List<ScrapeLogDTO> recentScrapes = recentPage.getContent().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        return DashboardStatsDTO.builder()
                .totalJobs(totalJobs)
                .activeJobs(activeJobs)
                .totalCompanies(totalCompanies)
                .totalUsers(totalUsers)
                .totalSources(totalSources)
                .activeSources(activeSources)
                .recentScrapes(recentScrapes)
                .build();
    }

    /**
     * Get all scrape sources.
     */
    @Transactional(readOnly = true)
    public List<ScrapeSource> getSources() {
        return scrapeSourceRepository.findAll();
    }

    /**
     * Manually trigger a synchronization run for a scrape source.
     */
    public void triggerSync(Long sourceId) {
        log.info("Admin manual trigger sync requested for source ID: {}", sourceId);
        // Execute asynchronously or synchronously depending on context. Synchronous is simpler for REST feedback.
        scraperEngine.runScraper(sourceId);
    }

    /**
     * Fetch paginated list of scrape execution logs.
     */
    @Transactional(readOnly = true)
    public Page<ScrapeLogDTO> getLogs(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<ScrapeLog> logPage = scrapeLogRepository.findAllByOrderByStartedAtDesc(pageable);
        return logPage.map(this::convertToDTO);
    }

    /**
     * Map a ScrapeLog model to a ScrapeLogDTO.
     */
    private ScrapeLogDTO convertToDTO(ScrapeLog logEntry) {
        String sourceName = scrapeSourceRepository.findById(logEntry.getSourceId())
                .map(ScrapeSource::getName)
                .orElse("Unknown Source");

        return ScrapeLogDTO.builder()
                .id(logEntry.getId())
                .sourceId(logEntry.getSourceId())
                .sourceName(sourceName)
                .startedAt(logEntry.getStartedAt())
                .finishedAt(logEntry.getFinishedAt())
                .status(logEntry.getStatus())
                .jobsFound(logEntry.getJobsFound())
                .jobsNew(logEntry.getJobsNew())
                .jobsUpdated(logEntry.getJobsUpdated())
                .jobsUnchanged(logEntry.getJobsUnchanged())
                .errorMessage(logEntry.getErrorMessage())
                .build();
    }
}
