package com.careerhub.bookmark.service;

import com.careerhub.bookmark.dto.BookmarkDTO;
import com.careerhub.bookmark.dto.CreateBookmarkRequest;
import com.careerhub.bookmark.model.Bookmark;
import com.careerhub.bookmark.repository.BookmarkRepository;
import com.careerhub.common.dto.PagedResponse;
import com.careerhub.common.exception.ResourceNotFoundException;
import com.careerhub.job.model.Job;
import com.careerhub.job.model.JobStatus;
import com.careerhub.job.repository.JobRepository;
import com.careerhub.job.service.JobService;
import com.careerhub.user.model.User;
import com.careerhub.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Bookmark Service
 */
@Service
@RequiredArgsConstructor
public class BookmarkService {

    private final BookmarkRepository bookmarkRepository;
    private final JobRepository jobRepository;
    private final UserRepository userRepository;
    private final JobService jobService;

    /**
     * Create a new bookmark for a user.
     */
    @Transactional
    public BookmarkDTO createBookmark(Long userId, CreateBookmarkRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        
        Job job = jobRepository.findById(request.getJobId())
                .orElseThrow(() -> new ResourceNotFoundException("Job", "id", request.getJobId()));

        // BR-003: No duplicate bookmarks
        if (bookmarkRepository.existsByUserIdAndJobId(userId, request.getJobId())) {
            throw new IllegalStateException("You have already bookmarked this job");
        }

        // Business Rule: No bookmarking closed jobs
        if (job.getStatus() != JobStatus.ACTIVE) {
            throw new IllegalStateException("Cannot bookmark a job that is not active");
        }

        Bookmark bookmark = Bookmark.builder()
                .user(user)
                .job(job)
                .collectionName(request.getCollectionName() != null ? request.getCollectionName() : "default")
                .build();

        Bookmark saved = bookmarkRepository.save(bookmark);
        return convertToDTO(saved);
    }

    /**
     * Delete a bookmark by ID.
     */
    @Transactional
    public void deleteBookmark(Long userId, Long bookmarkId) {
        Bookmark bookmark = bookmarkRepository.findById(bookmarkId)
                .orElseThrow(() -> new ResourceNotFoundException("Bookmark", "id", bookmarkId));

        if (!bookmark.getUser().getId().equals(userId)) {
            throw new IllegalStateException("You do not own this bookmark");
        }

        bookmarkRepository.delete(bookmark);
    }

    /**
     * Get paginated bookmarks for a user.
     */
    @Transactional(readOnly = true)
    public PagedResponse<BookmarkDTO> getBookmarks(Long userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, Math.min(size, 50), Sort.by("createdAt").descending());
        Page<Bookmark> bookmarkPage = bookmarkRepository.findByUserId(userId, pageable);
        
        return PagedResponse.<BookmarkDTO>builder()
                .content(bookmarkPage.getContent().stream().map(this::convertToDTO).toList())
                .page(bookmarkPage.getNumber())
                .size(bookmarkPage.getSize())
                .totalElements(bookmarkPage.getTotalElements())
                .totalPages(bookmarkPage.getTotalPages())
                .last(bookmarkPage.isLast())
                .build();
    }

    /**
     * Map Bookmark entity to BookmarkDTO.
     */
    private BookmarkDTO convertToDTO(Bookmark bookmark) {
        return BookmarkDTO.builder()
                .id(bookmark.getId())
                .job(jobService.toDTO(bookmark.getJob()))
                .collectionName(bookmark.getCollectionName())
                .createdAt(bookmark.getCreatedAt())
                .build();
    }
}
