package com.arogya.dto;

import lombok.Data;

/**
 * DTO for approving an appointment (counselor provides meeting link and remarks).
 */
@Data
public class ApproveAppointmentRequest {
    private String meetingLink;
    private String remarks;
}
