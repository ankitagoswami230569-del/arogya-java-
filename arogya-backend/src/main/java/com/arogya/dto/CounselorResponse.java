package com.arogya.dto;

import lombok.Builder;
import lombok.Data;

/**
 * DTO for counselor response data.
 */
@Data
@Builder
public class CounselorResponse {
    private Long id;
    private String specialization;
    private Integer experience;
    private String availability;
    private Long userId;
    private String name;
    private String email;
}
