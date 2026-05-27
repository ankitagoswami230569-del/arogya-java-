package com.arogya.dto;

import com.arogya.entity.enums.MoodType;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDate;

/**
 * DTO for submitting a daily mood entry.
 */
@Data
public class MoodRequest {

    @NotNull(message = "Mood type is required")
    private MoodType mood;

    @Size(max = 500, message = "Note cannot exceed 500 characters")
    private String note;

    private LocalDate date;

    @NotNull(message = "Stress level is required")
    @Min(value = 1, message = "Stress level must be at least 1")
    @Max(value = 10, message = "Stress level cannot exceed 10")
    private Integer stressLevel;
}
