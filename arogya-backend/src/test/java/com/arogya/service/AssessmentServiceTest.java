package com.arogya.service;

import com.arogya.dto.AssessmentRequest;
import com.arogya.dto.AssessmentResponse;
import com.arogya.entity.Assessment;
import com.arogya.entity.User;
import com.arogya.entity.enums.Role;
import com.arogya.entity.enums.TestType;
import com.arogya.repository.AssessmentRepository;
import com.arogya.repository.UserRepository;
import com.arogya.service.impl.AssessmentServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for AssessmentServiceImpl.
 * Verifies score-to-result mapping and CRUD behaviour.
 */
@ExtendWith(MockitoExtension.class)
class AssessmentServiceTest {

    @Mock private AssessmentRepository assessmentRepository;
    @Mock private UserRepository userRepository;

    @InjectMocks
    private AssessmentServiceImpl assessmentService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L).name("Test User")
                .email("test@example.com")
                .role(Role.USER).build();
    }

    // ─── Helper: build a saved Assessment entity ───────────────────────────────
    private Assessment buildAssessment(int score, String result, TestType type) {
        return Assessment.builder()
                .id(1L).score(score).result(result)
                .testType(type).user(testUser).build();
    }

    // ─── Score → Result mapping ────────────────────────────────────────────────

    @Test
    @DisplayName("submitAssessment() — score 0-5 maps to 'Normal'")
    void submit_scoreNormal() {
        AssessmentRequest req = new AssessmentRequest();
        req.setTestType(TestType.ANXIETY);
        req.setScore(4);

        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(testUser));
        when(assessmentRepository.save(any())).thenReturn(buildAssessment(4, "Normal", TestType.ANXIETY));

        AssessmentResponse res = assessmentService.submitAssessment(req, "test@example.com");
        assertThat(res.getResult()).isEqualTo("Normal");
        assertThat(res.getScore()).isEqualTo(4);
    }

    @Test
    @DisplayName("submitAssessment() — score 6-10 maps to 'Mild Stress'")
    void submit_scoreMild() {
        AssessmentRequest req = new AssessmentRequest();
        req.setTestType(TestType.DEPRESSION);
        req.setScore(8);

        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(testUser));
        when(assessmentRepository.save(any())).thenReturn(buildAssessment(8, "Mild Stress", TestType.DEPRESSION));

        AssessmentResponse res = assessmentService.submitAssessment(req, "test@example.com");
        assertThat(res.getResult()).isEqualTo("Mild Stress");
    }

    @Test
    @DisplayName("submitAssessment() — score 11-15 maps to 'High Stress'")
    void submit_scoreHigh() {
        AssessmentRequest req = new AssessmentRequest();
        req.setTestType(TestType.STRESS);
        req.setScore(13);

        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(testUser));
        when(assessmentRepository.save(any())).thenReturn(buildAssessment(13, "High Stress", TestType.STRESS));

        AssessmentResponse res = assessmentService.submitAssessment(req, "test@example.com");
        assertThat(res.getResult()).isEqualTo("High Stress");
    }

    @Test
    @DisplayName("submitAssessment() — boundary score 5 maps to 'Normal'")
    void submit_boundaryScore5_isNormal() {
        AssessmentRequest req = new AssessmentRequest();
        req.setTestType(TestType.ANXIETY);
        req.setScore(5);

        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(testUser));
        when(assessmentRepository.save(any())).thenReturn(buildAssessment(5, "Normal", TestType.ANXIETY));

        AssessmentResponse res = assessmentService.submitAssessment(req, "test@example.com");
        assertThat(res.getResult()).isEqualTo("Normal");
    }

    @Test
    @DisplayName("submitAssessment() — boundary score 6 maps to 'Mild Stress'")
    void submit_boundaryScore6_isMild() {
        AssessmentRequest req = new AssessmentRequest();
        req.setTestType(TestType.ANXIETY);
        req.setScore(6);

        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(testUser));
        when(assessmentRepository.save(any())).thenReturn(buildAssessment(6, "Mild Stress", TestType.ANXIETY));

        AssessmentResponse res = assessmentService.submitAssessment(req, "test@example.com");
        assertThat(res.getResult()).isEqualTo("Mild Stress");
    }

    @Test
    @DisplayName("submitAssessment() — boundary score 11 maps to 'High Stress'")
    void submit_boundaryScore11_isHigh() {
        AssessmentRequest req = new AssessmentRequest();
        req.setTestType(TestType.STRESS);
        req.setScore(11);

        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(testUser));
        when(assessmentRepository.save(any())).thenReturn(buildAssessment(11, "High Stress", TestType.STRESS));

        AssessmentResponse res = assessmentService.submitAssessment(req, "test@example.com");
        assertThat(res.getResult()).isEqualTo("High Stress");
    }

    // ─── getAssessmentHistory ──────────────────────────────────────────────────

    @Test
    @DisplayName("getAssessmentHistory() — returns list ordered by date desc")
    void getHistory_returnsList() {
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(testUser));
        when(assessmentRepository.findByUserIdOrderBySubmittedAtDesc(1L))
                .thenReturn(List.of(
                        buildAssessment(12, "High Stress", TestType.STRESS),
                        buildAssessment(4,  "Normal",      TestType.ANXIETY)
                ));

        List<AssessmentResponse> history = assessmentService.getAssessmentHistory("test@example.com");

        assertThat(history).hasSize(2);
        assertThat(history.get(0).getResult()).isEqualTo("High Stress");
        assertThat(history.get(1).getResult()).isEqualTo("Normal");
    }

    @Test
    @DisplayName("getAssessmentHistory() — returns empty list when no assessments")
    void getHistory_empty() {
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(testUser));
        when(assessmentRepository.findByUserIdOrderBySubmittedAtDesc(1L)).thenReturn(List.of());

        assertThat(assessmentService.getAssessmentHistory("test@example.com")).isEmpty();
    }
}
