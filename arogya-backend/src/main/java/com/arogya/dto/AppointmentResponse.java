package com.arogya.dto;

import com.arogya.entity.enums.AppointmentStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * DTO for appointment response data.
 */
@Data
@Builder
public class AppointmentResponse {
    private Long id;
    private LocalDateTime appointmentDate;
    private AppointmentStatus status;
    private String meetingLink;
    private String remarks;
    private LocalDateTime createdAt;
    // Patient info
    private Long userId;
    private String userName;
    private String userEmail;
    // Counselor info
    private Long counselorId;
    private String counselorName;
    private String specialization;
}
