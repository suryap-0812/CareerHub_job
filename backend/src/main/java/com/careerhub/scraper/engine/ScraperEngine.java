package com.careerhub.scraper.engine;

import com.careerhub.job.model.Job;
import com.careerhub.job.repository.JobRepository;
import com.careerhub.history.service.ChangeDetectorService;
import com.careerhub.scraper.dto.ScrapeResultDTO;
import com.careerhub.scraper.model.ScrapeLog;
import com.careerhub.scraper.model.ScrapeSource;
import com.careerhub.scraper.normalizer.JobNormalizer;
import com.careerhub.scraper.repository.ScrapeLogRepository;
import com.careerhub.scraper.repository.ScrapeSourceRepository;
import com.careerhub.job.service.DeduplicationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ScraperEngine {

    private final ScrapeSourceRepository scrapeSourceRepository;
    private final ScrapeLogRepository scrapeLogRepository;
    private final JobRepository jobRepository;
    private final JobNormalizer jobNormalizer;
    private final DeduplicationService deduplicationService;
    private final ChangeDetectorService changeDetectorService;
    private final List<BaseScraper> scrapers;

    /**
     * Run a scraper for a specific scrape source by ID.
     */
    @Transactional
    public ScrapeLog runScraper(Long sourceId) {
        Optional<ScrapeSource> sourceOpt = scrapeSourceRepository.findById(sourceId);
        if (sourceOpt.isEmpty()) {
            throw new IllegalArgumentException("Scrape source with ID " + sourceId + " not found.");
        }

        ScrapeSource source = sourceOpt.get();
        log.info("Request to run scraper '{}' (Type: {})", source.getName(), source.getScraperType());

        // Spawn a log record
        ScrapeLog scrapeLog = ScrapeLog.builder()
                .sourceId(source.getId())
                .startedAt(OffsetDateTime.now())
                .status("RUNNING")
                .jobsFound(0)
                .jobsNew(0)
                .jobsUpdated(0)
                .jobsUnchanged(0)
                .metadata("{}")
                .build();
        scrapeLog = scrapeLogRepository.save(scrapeLog);

        // Resolve scraper strategy
        BaseScraper scraper = scrapers.stream()
                .filter(s -> s.getScraperType().equalsIgnoreCase(source.getScraperType()))
                .findFirst()
                .orElse(null);

        if (scraper == null) {
            String errorMsg = "No concrete scraper implementation found for scraper type: " + source.getScraperType();
            log.error(errorMsg);
            scrapeLog.setStatus("FAILED");
            scrapeLog.setFinishedAt(OffsetDateTime.now());
            scrapeLog.setErrorMessage(errorMsg);
            return scrapeLogRepository.save(scrapeLog);
        }

        try {
            // Run the scraper
            List<ScrapeResultDTO> rawResults = scraper.scrape(source);

            int found = rawResults.size();
            int newCount = 0;
            int updatedCount = 0;
            int unchangedCount = 0;

            for (ScrapeResultDTO resultDTO : rawResults) {
                try {
                    // Normalize to Job entity
                    Job normalizedJob = jobNormalizer.normalize(resultDTO, source.getId());

                    // Generate fingerprint
                    String fingerprint = deduplicationService.generateFingerprint(
                            normalizedJob.getTitle(),
                            normalizedJob.getCompany().getId(),
                            normalizedJob.getLocation()
                    );
                    normalizedJob.setFingerprintHash(fingerprint);

                    // Check for duplicate
                    Optional<Job> duplicateOpt = deduplicationService.findDuplicate(fingerprint);

                    if (duplicateOpt.isPresent()) {
                        Job existingJob = duplicateOpt.get();
                        // Diffs old vs new and records changes in JobHistory
                        boolean changed = changeDetectorService.detectAndLogChanges(existingJob, normalizedJob);
                        if (changed) {
                            jobRepository.save(existingJob);
                            updatedCount++;
                        } else {
                            unchangedCount++;
                        }
                    } else {
                        jobRepository.save(normalizedJob);
                        newCount++;
                    }
                } catch (Exception e) {
                    log.error("Failed to process scraped job item: '{}'. Error: {}", resultDTO.getTitle(), e.getMessage(), e);
                }
            }

            // Update source metadata
            source.setLastSyncedAt(OffsetDateTime.now());
            scrapeSourceRepository.save(source);

            // Update log metrics
            scrapeLog.setJobsFound(found);
            scrapeLog.setJobsNew(newCount);
            scrapeLog.setJobsUpdated(updatedCount);
            scrapeLog.setJobsUnchanged(unchangedCount);
            scrapeLog.setStatus("SUCCESS");
            scrapeLog.setFinishedAt(OffsetDateTime.now());
            log.info("Scraper '{}' run SUCCESS. Found: {}, New: {}, Updated: {}, Unchanged: {}",
                    source.getName(), found, newCount, updatedCount, unchangedCount);

        } catch (Exception e) {
            log.error("Scraper run encountered critical error: {}", e.getMessage(), e);
            scrapeLog.setStatus("FAILED");
            scrapeLog.setFinishedAt(OffsetDateTime.now());
            scrapeLog.setErrorMessage(e.getMessage());
        }

        return scrapeLogRepository.save(scrapeLog);
    }
}
