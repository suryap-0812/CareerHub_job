package com.careerhub.scraper.repository;

import com.careerhub.scraper.model.ScrapeSource;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ScrapeSourceRepository extends JpaRepository<ScrapeSource, Long> {
    List<ScrapeSource> findByIsActiveTrue();
    Optional<ScrapeSource> findByNameIgnoreCase(String name);
    long countByIsActive(boolean isActive);
}
