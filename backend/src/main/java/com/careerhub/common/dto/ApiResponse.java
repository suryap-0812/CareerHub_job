package com.careerhub.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Standard API Response Wrapper
 * 
 * SYSTEM DESIGN NOTE:
 * Every API response (success or error) follows this structure.
 * This gives frontend developers a predictable contract:
 * 
 *   { success: true, message: "...", data: { ... } }
 *   { success: false, message: "Error message", data: null }
 * 
 * Benefits:
 * 1. Frontend can always check response.data.success
 * 2. Error messages are structured, not buried in HTTP status text
 * 3. Generic type T allows any payload
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ApiResponse<T> {
    private boolean success;
    private String message;
    private T data;

    public static <T> ApiResponse<T> success(T data) {
        return ApiResponse.<T>builder()
                .success(true)
                .message("Success")
                .data(data)
                .build();
    }

    public static <T> ApiResponse<T> success(String message, T data) {
        return ApiResponse.<T>builder()
                .success(true)
                .message(message)
                .data(data)
                .build();
    }

    public static <T> ApiResponse<T> error(String message) {
        return ApiResponse.<T>builder()
                .success(false)
                .message(message)
                .data(null)
                .build();
    }
}
