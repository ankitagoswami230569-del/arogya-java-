package com.arogya.controller;

import com.arogya.dto.AppointmentRequest;
import com.arogya.dto.AppointmentResponse;
import com.arogya.dto.ApproveAppointmentRequest;
import com.arogya.service.AppointmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for appointment management endpoints.
 */
@RestController
@RequestMapping("/appointment")
@RequiredArgsConstructor
@Tag(name = "Appointments", description = "Appointment booking and management APIs")
@SecurityRequirement(name = "bearerAuth")
public class AppointmentController {

    private final AppointmentService appointmentService;

    // POST /appointment/book
    @PostMapping("/book")
    @Operation(summary = "Book an appointment with a counselor")
    public ResponseEntity<AppointmentResponse> bookAppointment(
            @Valid @RequestBody AppointmentRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(appointmentService.bookAppointment(request, userDetails.getUsername()));
    }

    // PUT /appointment/approve/{id}
    @PutMapping("/approve/{id}")
    @PreAuthorize("hasAnyRole('COUNSELOR', 'ADMIN')")
    @Operation(summary = "Approve an appointment (Counselor/Admin only)")
    public ResponseEntity<AppointmentResponse> approveAppointment(
            @PathVariable Long id,
            @RequestBody ApproveAppointmentRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(
                appointmentService.approveAppointment(id, request, userDetails.getUsername()));
    }

    // PUT /appointment/reject/{id}
    @PutMapping("/reject/{id}")
    @PreAuthorize("hasAnyRole('COUNSELOR', 'ADMIN')")
    @Operation(summary = "Reject an appointment (Counselor/Admin only)")
    public ResponseEntity<AppointmentResponse> rejectAppointment(
            @PathVariable Long id,
            @RequestParam(required = false) String remarks,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(
                appointmentService.rejectAppointment(id, remarks, userDetails.getUsername()));
    }

    // GET /appointment/my
    @GetMapping("/my")
    @Operation(summary = "Get appointments for the logged-in user")
    public ResponseEntity<List<AppointmentResponse>> getMyAppointments(
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(appointmentService.getMyAppointments(userDetails.getUsername()));
    }

    // GET /appointment/counselor
    @GetMapping("/counselor")
    @PreAuthorize("hasAnyRole('COUNSELOR', 'ADMIN')")
    @Operation(summary = "Get appointments for the logged-in counselor")
    public ResponseEntity<List<AppointmentResponse>> getCounselorAppointments(
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(appointmentService.getCounselorAppointments(userDetails.getUsername()));
    }

    // GET /appointment/all (admin)
    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get all appointments (Admin only)")
    public ResponseEntity<List<AppointmentResponse>> getAllAppointments() {
        return ResponseEntity.ok(appointmentService.getAllAppointments());
    }
}
