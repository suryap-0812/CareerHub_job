package com.careerhub.history.service;

import com.careerhub.history.model.JobHistory;
import com.careerhub.history.repository.JobHistoryRepository;
import com.careerhub.job.model.Job;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Slf4j
public class ChangeDetectorService {

    private final JobHistoryRepository jobHistoryRepository;

    /**
     * Compare existing job properties with new job properties.
     * Logs any modification in the job_history table.
     */
    @Transactional
    public boolean detectAndLogChanges(Job existingJob, Job newJob) {
        boolean changed = false;

        // Compare Title
        if (!Objects.equals(existingJob.getTitle(), newJob.getTitle())) {
            logChange(existingJob, "title", existingJob.getTitle(), newJob.getTitle());
            existingJob.setTitle(newJob.getTitle());
            changed = true;
        }

        // Compare Description
        if (!Objects.equals(existingJob.getDescription(), newJob.getDescription())) {
            logChange(existingJob, "description", "[Length " + (existingJob.getDescription() != null ? existingJob.getDescription().length() : 0) + "]", "[Length " + (newJob.getDescription() != null ? newJob.getDescription().length() : 0) + "]");
            existingJob.setDescription(newJob.getDescription());
            changed = true;
        }

        // Compare Location
        if (!Objects.equals(existingJob.getLocation(), newJob.getLocation())) {
            logChange(existingJob, "location", existingJob.getLocation(), newJob.getLocation());
            existingJob.setLocation(newJob.getLocation());
            changed = true;
        }

        // Compare Salary Min
        if (existingJob.getSalaryMin() == null || newJob.getSalaryMin() == null || existingJob.getSalaryMin().compareTo(newJob.getSalaryMin()) != 0) {
            if (!Objects.equals(existingJob.getSalaryMin(), newJob.getSalaryMin())) {
                logChange(existingJob, "salary_min", 
                        existingJob.getSalaryMin() != null ? existingJob.getSalaryMin().toString() : null, 
                        newJob.getSalaryMin() != null ? newJob.getSalaryMin().toString() : null);
                existingJob.setSalaryMin(newJob.getSalaryMin());
                changed = true;
            }
        }

        // Compare Salary Max
        if (existingJob.getSalaryMax() == null || newJob.getSalaryMax() == null || existingJob.getSalaryMax().compareTo(newJob.getSalaryMax()) != 0) {
            if (!Objects.equals(existingJob.getSalaryMax(), newJob.getSalaryMax())) {
                logChange(existingJob, "salary_max", 
                        existingJob.getSalaryMax() != null ? existingJob.getSalaryMax().toString() : null, 
                        newJob.getSalaryMax() != null ? newJob.getSalaryMax().toString() : null);
                existingJob.setSalaryMax(newJob.getSalaryMax());
                changed = true;
            }
        }

        // Compare Status
        if (existingJob.getStatus() != newJob.getStatus()) {
            logChange(existingJob, "status", 
                    existingJob.getStatus() != null ? existingJob.getStatus().name() : null, 
                    newJob.getStatus() != null ? newJob.getStatus().name() : null);
            existingJob.setStatus(newJob.getStatus());
            changed = true;
        }

        // Compare Deadline
        if (!Objects.equals(existingJob.getDeadline(), newJob.getDeadline())) {
            logChange(existingJob, "deadline", 
                    existingJob.getDeadline() != null ? existingJob.getDeadline().toString() : null, 
                    newJob.getDeadline() != null ? newJob.getDeadline().toString() : null);
            existingJob.setDeadline(newJob.getDeadline());
            changed = true;
        }

        if (changed) {
            existingJob.setUpdatedAt(OffsetDateTime.now());
        }

        return changed;
    }

    private void logChange(Job job, String field, String oldValue, String newValue) {
        JobHistory history = JobHistory.builder()
                .job(job)
                .fieldChanged(field)
                .oldValue(oldValue)
                .newValue(newValue)
                .detectedAt(OffsetDateTime.now())
                .build();
        jobHistoryRepository.save(history);
        log.info("Job {} updated: field '{}' changed from '{}' to '{}'", job.getId(), field, oldValue, newValue);
    }
}
