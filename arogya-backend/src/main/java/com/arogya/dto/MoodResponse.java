package com.arogya.dto;

import com.arogya.entity.enums.MoodType;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO for mood response data.
 */
@Data
@Builder
public class MoodResponse {
    private Long id;
    private MoodType mood;
    private String note;
    private LocalDate date;
    private Integer stressLevel;
    private LocalDateTime createdAt;
    private Long userId;
    private String userName;
}
