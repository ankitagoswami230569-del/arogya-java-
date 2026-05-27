package com.arogya.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

/**
 * DTO for creating/updating a counselor profile.
 */
@Data
public class CounselorRequest {

    @NotNull(message = "User ID is required")
    private Long userId;

    @NotBlank(message = "Specialization is required")
    private String specialization;

    @NotNull(message = "Experience is required")
    @Min(value = 0, message = "Experience cannot be negative")
    private Integer experience;

    private String availability;
}
