package com.arogya.dto;

import com.arogya.entity.enums.WellnessCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * DTO for creating a new wellness content item (Admin only).
 */
@Data
public class WellnessRequest {

    @NotBlank(message = "Title is required")
    private String title;

    @NotBlank(message = "Description is required")
    private String description;

    @NotNull(message = "Category is required")
    private WellnessCategory category;
}
