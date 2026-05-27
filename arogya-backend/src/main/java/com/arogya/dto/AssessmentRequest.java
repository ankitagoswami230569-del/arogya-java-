package com.arogya.dto;

import com.arogya.entity.enums.TestType;
import jakarta.validation.constraints.*;
import lombok.Data;

/**
 * DTO for submitting a mental health assessment.
 */
@Data
public class AssessmentRequest {

    @NotNull(message = "Test type is required")
    private TestType testType;

    @NotNull(message = "Score is required")
    @Min(value = 0, message = "Score cannot be negative")
    @Max(value = 15, message = "Score cannot exceed 15")
    private Integer score;
}
