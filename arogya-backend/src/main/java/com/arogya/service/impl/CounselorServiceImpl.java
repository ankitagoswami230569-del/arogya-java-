package com.arogya.service.impl;

import com.arogya.dto.CounselorRequest;
import com.arogya.dto.CounselorResponse;
import com.arogya.entity.Counselor;
import com.arogya.entity.User;
import com.arogya.entity.enums.Role;
import com.arogya.exception.BadRequestException;
import com.arogya.exception.ResourceNotFoundException;
import com.arogya.repository.CounselorRepository;
import com.arogya.repository.UserRepository;
import com.arogya.service.CounselorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of CounselorService.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class CounselorServiceImpl implements CounselorService {

    private final CounselorRepository counselorRepository;
    private final UserRepository userRepository;

    // ─── Add a new counselor profile ──────────────────────────────────────────
    @Override
    public CounselorResponse addCounselor(CounselorRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", request.getUserId()));

        // Ensure user has COUNSELOR role
        if (user.getRole() != Role.COUNSELOR) {
            throw new BadRequestException("User must have COUNSELOR role to be added as a counselor.");
        }

        // Check if counselor profile already exists
        if (counselorRepository.existsByUserId(user.getId())) {
            throw new BadRequestException("Counselor profile already exists for this user.");
        }

        Counselor counselor = Counselor.builder()
                .specialization(request.getSpecialization())
                .experience(request.getExperience())
                .availability(request.getAvailability())
                .user(user)
                .build();

        Counselor saved = counselorRepository.save(counselor);
        log.info("Counselor profile created for user: {}", user.getEmail());
        return mapToResponse(saved);
    }

    // ─── Get all counselors ────────────────────────────────────────────────────
    @Override
    public List<CounselorResponse> getAllCounselors() {
        return counselorRepository.findAll()
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    // ─── Filter counselors by specialization ──────────────────────────────────
    @Override
    public List<CounselorResponse> getCounselorsBySpecialization(String specialization) {
        return counselorRepository.findBySpecializationContainingIgnoreCase(specialization)
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    // ─── Get counselor by ID ───────────────────────────────────────────────────
    @Override
    public CounselorResponse getCounselorById(Long id) {
        Counselor counselor = counselorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Counselor", "id", id));
        return mapToResponse(counselor);
    }

    // ─── Helper: Map Counselor entity to DTO ──────────────────────────────────
    private CounselorResponse mapToResponse(Counselor c) {
        return CounselorResponse.builder()
                .id(c.getId())
                .specialization(c.getSpecialization())
                .experience(c.getExperience())
                .availability(c.getAvailability())
                .userId(c.getUser().getId())
                .name(c.getUser().getName())
                .email(c.getUser().getEmail())
                .build();
    }
}
