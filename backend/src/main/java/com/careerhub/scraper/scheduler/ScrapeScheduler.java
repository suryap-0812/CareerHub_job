package com.careerhub.scraper.scheduler;

import com.careerhub.scraper.engine.ScraperEngine;
import com.careerhub.scraper.model.ScrapeSource;
import com.careerhub.scraper.repository.ScrapeSourceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class ScrapeScheduler {

    private final ScrapeSourceRepository scrapeSourceRepository;
    private final ScraperEngine scraperEngine;

    /**
     * Periodically checks and runs all active scraper sources.
     * Runs 1 minute after application startup (initialDelay), and then every 6 hours.
     */
    @Scheduled(initialDelay = 60000, fixedDelay = 21600000)
    public void runScheduledScrapers() {
        log.info("Scheduled job execution started: checking active scraper sources.");
        List<ScrapeSource> activeSources = scrapeSourceRepository.findByIsActiveTrue();

        log.info("Found {} active scraper sources to execute.", activeSources.size());
        for (ScrapeSource source : activeSources) {
            try {
                log.info("Executing scheduled sync for source: {}", source.getName());
                scraperEngine.runScraper(source.getId());
            } catch (Exception e) {
                log.error("Scheduled scrape sync failed for source '{}': {}", source.getName(), e.getMessage());
            }
        }
        log.info("Scheduled job execution finished.");
    }
}
