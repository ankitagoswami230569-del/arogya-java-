package com.arogya.dto;

import com.arogya.entity.enums.TestType;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * DTO for assessment response data.
 */
@Data
@Builder
public class AssessmentResponse {
    private Long id;
    private Integer score;
    private String result;
    private TestType testType;
    private LocalDateTime submittedAt;
    private Long userId;
    private String userName;
}
