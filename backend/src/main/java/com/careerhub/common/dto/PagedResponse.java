package com.careerhub.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Paginated Response DTO
 * 
 * SYSTEM DESIGN NOTE:
 * All list endpoints return paginated data via this wrapper.
 * This prevents the "load everything" anti-pattern that would:
 * 1. Overwhelm the database (SELECT * FROM jobs — 1M rows)
 * 2. Crash the frontend (rendering 1M job cards)
 * 3. Use excessive bandwidth
 * 
 * Instead: GET /api/jobs?page=0&size=20 returns 20 jobs + metadata.
 * The frontend uses totalPages to show pagination controls.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PagedResponse<T> {
    private List<T> content;
    private int page;
    private int size;
    private long totalElements;
    private int totalPages;
    private boolean last;
}
