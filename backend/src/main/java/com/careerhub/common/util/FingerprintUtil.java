package com.careerhub.common.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Fingerprint Utility
 * 
 * SYSTEM DESIGN NOTE:
 * This is the DEDUPLICATION ENGINE.
 * 
 * Problem: The same job can appear on multiple sources.
 * "Software Engineer at Google in Bangalore" might appear on both
 * Indeed and LinkedIn. We need to detect this as the same job.
 * 
 * Solution: Compute a SHA-256 hash of normalized (title + company + location).
 * Two jobs with the same fingerprint are considered duplicates.
 * 
 * The UNIQUE constraint on fingerprint_hash in PostgreSQL ensures
 * duplicates are rejected at the database level (belt + suspenders).
 * 
 * Normalization: lowercase + trim + collapse whitespace
 * This ensures "Software  Engineer" and "software engineer" produce the same hash.
 */
public class FingerprintUtil {

    /**
     * Generate a SHA-256 fingerprint for a job listing.
     */
    public static String generateJobFingerprint(String title, Long companyId, String location) {
        String normalized = normalize(title) + "|" + companyId + "|" + normalize(location);
        return sha256(normalized);
    }

    private static String normalize(String input) {
        if (input == null) return "";
        return input.toLowerCase().trim().replaceAll("\\s+", " ");
    }

    private static String sha256(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : hash) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 not available", e);
        }
    }
}
