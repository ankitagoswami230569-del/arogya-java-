package com.arogya.service.impl;

import com.arogya.dto.AdminStatsResponse;
import com.arogya.dto.PostResponse;
import com.arogya.dto.UserResponse;
import com.arogya.entity.enums.AppointmentStatus;
import com.arogya.exception.ResourceNotFoundException;
import com.arogya.repository.*;
import com.arogya.service.AdminService;
import com.arogya.service.CommunityService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of AdminService.
 * Provides admin dashboard statistics and moderation tools.
 */
@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private final UserRepository userRepository;
    private final CounselorRepository counselorRepository;
    private final AppointmentRepository appointmentRepository;
    private final CommunityPostRepository postRepository;
    private final AssessmentRepository assessmentRepository;
    private final CommunityService communityService;

    // ─── Dashboard statistics ──────────────────────────────────────────────────
    @Override
    public AdminStatsResponse getDashboardStats() {
        return AdminStatsResponse.builder()
                .totalUsers(userRepository.count())
                .totalCounselors(counselorRepository.count())
                .totalAppointments(appointmentRepository.count())
                .pendingAppointments(appointmentRepository.countByStatus(AppointmentStatus.PENDING))
                .approvedAppointments(appointmentRepository.countByStatus(AppointmentStatus.APPROVED))
                .totalPosts(postRepository.count())
                .reportedPosts(postRepository.findByReportsCountGreaterThanEqual(1).size())
                .totalAssessments(assessmentRepository.count())
                .build();
    }

    // ─── Get all users ─────────────────────────────────────────────────────────
    @Override
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(u -> UserResponse.builder()
                        .id(u.getId())
                        .name(u.getName())
                        .email(u.getEmail())
                        .role(u.getRole())
                        .age(u.getAge())
                        .gender(u.getGender())
                        .createdAt(u.getCreatedAt())
                        .build())
                .collect(Collectors.toList());
    }

    // ─── Get reported posts ────────────────────────────────────────────────────
    @Override
    public List<PostResponse> getReportedPosts() {
        return postRepository.findByReportsCountGreaterThanEqual(1)
                .stream()
                .map(p -> communityService.getPostById(p.getId()))
                .collect(Collectors.toList());
    }

    // ─── Delete a post ─────────────────────────────────────────────────────────
    @Override
    public void deletePost(Long postId) {
        if (!postRepository.existsById(postId)) {
            throw new ResourceNotFoundException("Post", "id", postId);
        }
        postRepository.deleteById(postId);
    }

    // ─── Delete a user ─────────────────────────────────────────────────────────
    @Override
    public void deleteUser(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User", "id", userId);
        }
        userRepository.deleteById(userId);
    }
}
