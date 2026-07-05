package com.careerhub.bookmark.controller;

import com.careerhub.bookmark.dto.BookmarkDTO;
import com.careerhub.bookmark.dto.CreateBookmarkRequest;
import com.careerhub.bookmark.service.BookmarkService;
import com.careerhub.common.dto.ApiResponse;
import com.careerhub.common.dto.PagedResponse;
import com.careerhub.common.exception.ResourceNotFoundException;
import com.careerhub.user.model.User;
import com.careerhub.user.repository.UserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

/**
 * Bookmark Controller
 * 
 * SYSTEM DESIGN NOTE:
 * All endpoints are secured. Leverages @AuthenticationPrincipal to identify
 * the logged-in user.
 */
@RestController
@RequestMapping("/bookmarks")
@RequiredArgsConstructor
public class BookmarkController {

    private final BookmarkService bookmarkService;
    private final UserRepository userRepository;

    /**
     * POST /api/bookmarks
     * Save a job to bookmarks.
     */
    @PostMapping
    public ResponseEntity<ApiResponse<BookmarkDTO>> createBookmark(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody CreateBookmarkRequest request) {
        
        User user = getUserByDetails(userDetails);
        BookmarkDTO bookmark = bookmarkService.createBookmark(user.getId(), request);
        return ResponseEntity.ok(ApiResponse.success("Job bookmarked successfully", bookmark));
    }

    /**
     * DELETE /api/bookmarks/{id}
     * Remove a bookmark.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteBookmark(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id) {
        
        User user = getUserByDetails(userDetails);
        bookmarkService.deleteBookmark(user.getId(), id);
        return ResponseEntity.ok(ApiResponse.success("Bookmark removed successfully", null));
    }

    /**
     * GET /api/bookmarks
     * Get user's saved jobs.
     */
    @GetMapping
    public ResponseEntity<PagedResponse<BookmarkDTO>> getBookmarks(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        
        User user = getUserByDetails(userDetails);
        PagedResponse<BookmarkDTO> response = bookmarkService.getBookmarks(user.getId(), page, size);
        return ResponseEntity.ok(response);
    }

    private User getUserByDetails(UserDetails userDetails) {
        return userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", userDetails.getUsername()));
    }
}
