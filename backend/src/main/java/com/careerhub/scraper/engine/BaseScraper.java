package com.careerhub.scraper.engine;

import com.careerhub.scraper.dto.ScrapeResultDTO;
import com.careerhub.scraper.model.ScrapeSource;

import java.util.List;

/**
 * Base Scraper Template
 * 
 * SYSTEM DESIGN NOTE:
 * This abstract class defines the Strategy pattern interface for scrapers.
 * Each data source type (Indeed, LinkedIn, Internshala) must implement a concrete scraper.
 */
public abstract class BaseScraper {

    /**
     * Get the unique scraper type name matching the value in the scrape_sources table.
     */
    public abstract String getScraperType();

    /**
     * Execute the scraping run for the given source config.
     */
    public abstract List<ScrapeResultDTO> scrape(ScrapeSource source) throws Exception;
}
