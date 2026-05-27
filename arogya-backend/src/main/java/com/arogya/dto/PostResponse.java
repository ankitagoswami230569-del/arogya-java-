package com.arogya.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO for community post response data.
 */
@Data
@Builder
public class PostResponse {
    private Long id;
    private String title;
    private String content;
    private String anonymousName;
    private LocalDateTime createdAt;
    private Integer likesCount;
    private Integer reportsCount;
    private Long userId;
    private String authorName; // shown as anonymous if anonymousName is set
    private List<CommentResponse> comments;
}
