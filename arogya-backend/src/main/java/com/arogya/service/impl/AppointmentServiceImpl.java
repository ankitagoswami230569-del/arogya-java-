package com.arogya.service.impl;

import com.arogya.dto.AppointmentRequest;
import com.arogya.dto.AppointmentResponse;
import com.arogya.dto.ApproveAppointmentRequest;
import com.arogya.entity.Appointment;
import com.arogya.entity.Counselor;
import com.arogya.entity.User;
import com.arogya.entity.enums.AppointmentStatus;
import com.arogya.exception.BadRequestException;
import com.arogya.exception.ResourceNotFoundException;
import com.arogya.repository.AppointmentRepository;
import com.arogya.repository.CounselorRepository;
import com.arogya.repository.UserRepository;
import com.arogya.service.AppointmentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of AppointmentService.
 * Handles booking, approval, rejection, and retrieval of appointments.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AppointmentServiceImpl implements AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final UserRepository userRepository;
    private final CounselorRepository counselorRepository;

    @Autowired(required = false)
    private JavaMailSender mailSender;

    // ─── Book an appointment ───────────────────────────────────────────────────
    @Override
    public AppointmentResponse bookAppointment(AppointmentRequest request, String email) {
        User user = getUserByEmail(email);
        Counselor counselor = counselorRepository.findById(request.getCounselorId())
                .orElseThrow(() -> new ResourceNotFoundException("Counselor", "id", request.getCounselorId()));

        Appointment appointment = Appointment.builder()
                .appointmentDate(request.getAppointmentDate())
                .status(AppointmentStatus.PENDING)
                .user(user)
                .counselor(counselor)
                .build();

        Appointment saved = appointmentRepository.save(appointment);
        log.info("Appointment booked by {} with counselor {}", email, counselor.getUser().getName());

        // Notify user via email
        sendAppointmentEmail(user.getEmail(), user.getName(),
                "Appointment Booked",
                "Your appointment with " + counselor.getUser().getName() +
                " on " + request.getAppointmentDate() + " has been booked. Status: PENDING.");

        return mapToResponse(saved);
    }

    // ─── Approve an appointment ────────────────────────────────────────────────
    @Override
    public AppointmentResponse approveAppointment(Long id, ApproveAppointmentRequest request, String counselorEmail) {
        Appointment appointment = getAppointmentById(id);

        if (appointment.getStatus() != AppointmentStatus.PENDING) {
            throw new BadRequestException("Only PENDING appointments can be approved.");
        }

        appointment.setStatus(AppointmentStatus.APPROVED);
        appointment.setMeetingLink(request.getMeetingLink());
        appointment.setRemarks(request.getRemarks());

        Appointment saved = appointmentRepository.save(appointment);
        log.info("Appointment {} approved by counselor {}", id, counselorEmail);

        // Notify patient
        sendAppointmentEmail(appointment.getUser().getEmail(), appointment.getUser().getName(),
                "Appointment Approved!",
                "Your appointment has been APPROVED!\n" +
                "Meeting Link: " + request.getMeetingLink() + "\n" +
                "Remarks: " + request.getRemarks());

        return mapToResponse(saved);
    }

    // ─── Reject an appointment ─────────────────────────────────────────────────
    @Override
    public AppointmentResponse rejectAppointment(Long id, String remarks, String counselorEmail) {
        Appointment appointment = getAppointmentById(id);

        if (appointment.getStatus() != AppointmentStatus.PENDING) {
            throw new BadRequestException("Only PENDING appointments can be rejected.");
        }

        appointment.setStatus(AppointmentStatus.REJECTED);
        appointment.setRemarks(remarks);

        Appointment saved = appointmentRepository.save(appointment);
        log.info("Appointment {} rejected by counselor {}", id, counselorEmail);

        // Notify patient
        sendAppointmentEmail(appointment.getUser().getEmail(), appointment.getUser().getName(),
                "Appointment Update",
                "Unfortunately, your appointment has been REJECTED.\nReason: " + remarks);

        return mapToResponse(saved);
    }

    // ─── Get appointments for logged-in user ───────────────────────────────────
    @Override
    public List<AppointmentResponse> getMyAppointments(String email) {
        User user = getUserByEmail(email);
        return appointmentRepository.findByUserIdOrderByAppointmentDateDesc(user.getId())
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    // ─── Get appointments for a counselor ─────────────────────────────────────
    @Override
    public List<AppointmentResponse> getCounselorAppointments(String counselorEmail) {
        User user = getUserByEmail(counselorEmail);
        Counselor counselor = counselorRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Counselor profile not found for: " + counselorEmail));
        return appointmentRepository.findByCounselorIdOrderByAppointmentDateDesc(counselor.getId())
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    // ─── Get all appointments (admin) ─────────────────────────────────────────
    @Override
    public List<AppointmentResponse> getAllAppointments() {
        return appointmentRepository.findAll()
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    // ─── Helper: Get appointment by ID ────────────────────────────────────────
    private Appointment getAppointmentById(Long id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment", "id", id));
    }

    // ─── Helper: Get user by email ─────────────────────────────────────────────
    private User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));
    }

    // ─── Helper: Send appointment email ───────────────────────────────────────
    private void sendAppointmentEmail(String to, String name, String subject, String body) {
        if (mailSender == null) return;
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(to);
            message.setSubject("AROGYA - " + subject);
            message.setText("Dear " + name + ",\n\n" + body + "\n\nTake care,\nThe AROGYA Team");
            mailSender.send(message);
        } catch (Exception e) {
            log.warn("Failed to send appointment email to {}: {}", to, e.getMessage());
        }
    }

    // ─── Helper: Map Appointment entity to DTO ────────────────────────────────
    private AppointmentResponse mapToResponse(Appointment a) {
        return AppointmentResponse.builder()
                .id(a.getId())
                .appointmentDate(a.getAppointmentDate())
                .status(a.getStatus())
                .meetingLink(a.getMeetingLink())
                .remarks(a.getRemarks())
                .createdAt(a.getCreatedAt())
                .userId(a.getUser().getId())
                .userName(a.getUser().getName())
                .userEmail(a.getUser().getEmail())
                .counselorId(a.getCounselor().getId())
                .counselorName(a.getCounselor().getUser().getName())
                .specialization(a.getCounselor().getSpecialization())
                .build();
    }
}
