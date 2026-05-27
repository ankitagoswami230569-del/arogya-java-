package com.arogya.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * DTO for booking an appointment with a counselor.
 */
@Data
public class AppointmentRequest {

    @NotNull(message = "Counselor ID is required")
    private Long counselorId;

    @NotNull(message = "Appointment date is required")
    @Future(message = "Appointment date must be in the future")
    private LocalDateTime appointmentDate;
}
