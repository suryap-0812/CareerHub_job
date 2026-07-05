package com.careerhub.scraper.repository;

import com.careerhub.scraper.model.ScrapeLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ScrapeLogRepository extends JpaRepository<ScrapeLog, Long> {
    List<ScrapeLog> findBySourceIdOrderByStartedAtDesc(Long sourceId);
    Page<ScrapeLog> findAllByOrderByStartedAtDesc(Pageable pageable);
}
