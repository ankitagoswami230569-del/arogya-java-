package com.arogya.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

/**
 * DTO for creating a community post.
 */
@Data
public class PostRequest {

    @NotBlank(message = "Title is required")
    @Size(max = 200, message = "Title cannot exceed 200 characters")
    private String title;

    @NotBlank(message = "Content is required")
    @Size(max = 2000, message = "Content cannot exceed 2000 characters")
    private String content;

    // Optional: user can choose an anonymous display name
    private String anonymousName;
}
