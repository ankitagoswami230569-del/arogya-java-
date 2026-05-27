package com.arogya.dto;

import com.arogya.entity.enums.WellnessCategory;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * DTO for wellness content response.
 */
@Data
@Builder
public class WellnessResponse {
    private Long id;
    private String title;
    private String description;
    private WellnessCategory category;
    private LocalDateTime createdAt;
}
