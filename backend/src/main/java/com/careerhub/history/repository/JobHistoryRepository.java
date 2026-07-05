package com.careerhub.history.repository;

import com.careerhub.history.model.JobHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JobHistoryRepository extends JpaRepository<JobHistory, Long> {
    List<JobHistory> findByJobIdOrderByDetectedAtDesc(Long jobId);
}
