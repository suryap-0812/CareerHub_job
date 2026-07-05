package com.careerhub.job.service;

import com.careerhub.common.util.FingerprintUtil;
import com.careerhub.job.model.Job;
import com.careerhub.job.repository.JobRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class DeduplicationService {

    private final JobRepository jobRepository;

    /**
     * Compute a job fingerprint and search for duplicates.
     */
    @Transactional(readOnly = true)
    public String generateFingerprint(String title, Long companyId, String location) {
        return FingerprintUtil.generateJobFingerprint(title, companyId, location);
    }

    /**
     * Look up an existing job by its fingerprint hash.
     */
    @Transactional(readOnly = true)
    public Optional<Job> findDuplicate(String fingerprintHash) {
        return jobRepository.findByFingerprintHash(fingerprintHash);
    }
}
