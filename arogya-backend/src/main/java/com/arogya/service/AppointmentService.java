package com.arogya.service;

import com.arogya.dto.AppointmentRequest;
import com.arogya.dto.AppointmentResponse;
import com.arogya.dto.ApproveAppointmentRequest;

import java.util.List;

/**
 * Service interface for appointment management.
 */
public interface AppointmentService {

    AppointmentResponse bookAppointment(AppointmentRequest request, String email);

    AppointmentResponse approveAppointment(Long id, ApproveAppointmentRequest request, String counselorEmail);

    AppointmentResponse rejectAppointment(Long id, String remarks, String counselorEmail);

    List<AppointmentResponse> getMyAppointments(String email);

    List<AppointmentResponse> getCounselorAppointments(String counselorEmail);

    List<AppointmentResponse> getAllAppointments();
}
