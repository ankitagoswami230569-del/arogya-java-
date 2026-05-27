package com.arogya.service.impl;

import com.arogya.dto.AssessmentRequest;
import com.arogya.dto.AssessmentResponse;
import com.arogya.entity.Assessment;
import com.arogya.entity.User;
import com.arogya.exception.ResourceNotFoundException;
import com.arogya.repository.AssessmentRepository;
import com.arogya.repository.UserRepository;
import com.arogya.service.AssessmentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of AssessmentService.
 * Score Logic: 0-5 = Normal, 6-10 = Mild Stress, 11-15 = High Stress
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AssessmentServiceImpl implements AssessmentService {

    private final AssessmentRepository assessmentRepository;
    private final UserRepository userRepository;

    // ─── Submit a mental health assessment ────────────────────────────────────
    @Override
    public AssessmentResponse submitAssessment(AssessmentRequest request, String email) {
        User user = getUserByEmail(email);

        // Calculate result based on score
        String result = calculateResult(request.getScore());

        Assessment assessment = Assessment.builder()
                .score(request.getScore())
                .result(result)
                .testType(request.getTestType())
                .user(user)
                .build();

        Assessment saved = assessmentRepository.save(assessment);
        log.info("Assessment submitted by user: {} | Score: {} | Result: {}", email, request.getScore(), result);
        return mapToResponse(saved);
    }

    // ─── Get assessment history for a user ────────────────────────────────────
    @Override
    public List<AssessmentResponse> getAssessmentHistory(String email) {
        User user = getUserByEmail(email);
        return assessmentRepository.findByUserIdOrderBySubmittedAtDesc(user.getId())
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // ─── Score interpretation logic ────────────────────────────────────────────
    private String calculateResult(int score) {
        if (score <= 5) return "Normal";
        else if (score <= 10) return "Mild Stress";
        else return "High Stress";
    }

    // ─── Helper: Get user by email ─────────────────────────────────────────────
    private User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));
    }

    // ─── Helper: Map Assessment entity to DTO ─────────────────────────────────
    private AssessmentResponse mapToResponse(Assessment a) {
        return AssessmentResponse.builder()
                .id(a.getId())
                .score(a.getScore())
                .result(a.getResult())
                .testType(a.getTestType())
                .submittedAt(a.getSubmittedAt())
                .userId(a.getUser().getId())
                .userName(a.getUser().getName())
                .build();
    }
}
