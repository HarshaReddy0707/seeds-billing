package com.venkataSai.seeds.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Standard API response envelope.
 * All endpoints return this structure so that the front-end
 * (or future mobile app) can consistently handle success/error.
 *
 * Example success:
 * {
 *   "success": true,
 *   "message": "Bill created successfully",
 *   "data": { ... },
 *   "timestamp": "2024-04-09T10:30:00"
 * }
 *
 * Example error:
 * {
 *   "success": false,
 *   "message": "Insufficient stock for product: Paddy BPT 5204",
 *   "data": null,
 *   "timestamp": "2024-04-09T10:30:00"
 * }
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {

    private boolean success;
    private String message;
    private T data;

    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();

    public static <T> ApiResponse<T> success(T data, String message) {
        return ApiResponse.<T>builder()
                .success(true)
                .message(message)
                .data(data)
                .build();
    }

    public static <T> ApiResponse<T> success(T data) {
        return success(data, "Operation successful");
    }

    public static <T> ApiResponse<T> error(String message) {
        return ApiResponse.<T>builder()
                .success(false)
                .message(message)
                .build();
    }
}
