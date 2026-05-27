package com.arogya.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

/**
 * DTO for adding a comment to a community post.
 */
@Data
public class CommentRequest {

    @NotNull(message = "Post ID is required")
    private Long postId;

    @NotBlank(message = "Comment content is required")
    @Size(max = 1000, message = "Comment cannot exceed 1000 characters")
    private String content;
}
