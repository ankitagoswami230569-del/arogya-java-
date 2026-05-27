package com.arogya.service;

import com.arogya.dto.MoodRequest;
import com.arogya.dto.MoodResponse;
import com.arogya.entity.Mood;
import com.arogya.entity.User;
import com.arogya.entity.enums.MoodType;
import com.arogya.entity.enums.Role;
import com.arogya.exception.ResourceNotFoundException;
import com.arogya.repository.MoodRepository;
import com.arogya.repository.UserRepository;
import com.arogya.service.impl.MoodServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for MoodServiceImpl.
 */
@ExtendWith(MockitoExtension.class)
class MoodServiceTest {

    @Mock private MoodRepository moodRepository;
    @Mock private UserRepository userRepository;

    @InjectMocks
    private MoodServiceImpl moodService;

    private User testUser;
    private Mood testMood;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L).name("Test User")
                .email("test@example.com")
                .role(Role.USER).build();

        testMood = Mood.builder()
                .id(1L).mood(MoodType.HAPPY)
                .note("Feeling great!")
                .stressLevel(3)
                .date(LocalDate.now())
                .user(testUser).build();
    }

    // ─── addMood ───────────────────────────────────────────────────────────────

    @Test
    @DisplayName("addMood() — saves mood and returns response DTO")
    void addMood_success() {
        MoodRequest request = new MoodRequest();
        request.setMood(MoodType.HAPPY);
        request.setNote("Feeling great!");
        request.setStressLevel(3);
        request.setDate(LocalDate.now());

        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(testUser));
        when(moodRepository.save(any(Mood.class))).thenReturn(testMood);

        MoodResponse response = moodService.addMood(request, "test@example.com");

        assertThat(response).isNotNull();
        assertThat(response.getMood()).isEqualTo(MoodType.HAPPY);
        assertThat(response.getStressLevel()).isEqualTo(3);
        assertThat(response.getUserId()).isEqualTo(1L);
        verify(moodRepository).save(any(Mood.class));
    }

    @Test
    @DisplayName("addMood() — uses today's date when date is null")
    void addMood_nullDate_usesToday() {
        MoodRequest request = new MoodRequest();
        request.setMood(MoodType.CALM);
        request.setStressLevel(2);
        request.setDate(null); // no date provided

        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(testUser));
        when(moodRepository.save(any(Mood.class))).thenAnswer(inv -> {
            Mood m = inv.getArgument(0);
            assertThat(m.getDate()).isEqualTo(LocalDate.now());
            return testMood;
        });

        moodService.addMood(request, "test@example.com");
        verify(moodRepository).save(any(Mood.class));
    }

    @Test
    @DisplayName("addMood() — throws ResourceNotFoundException for unknown email")
    void addMood_unknownUser_throws() {
        MoodRequest request = new MoodRequest();
        request.setMood(MoodType.SAD);
        request.setStressLevel(7);

        when(userRepository.findByEmail("nobody@example.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> moodService.addMood(request, "nobody@example.com"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // ─── getMoodHistory ────────────────────────────────────────────────────────

    @Test
    @DisplayName("getMoodHistory() — returns list of mood responses")
    void getMoodHistory_returnsList() {
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(testUser));
        when(moodRepository.findByUserIdOrderByDateDesc(1L)).thenReturn(List.of(testMood));

        List<MoodResponse> history = moodService.getMoodHistory("test@example.com");

        assertThat(history).hasSize(1);
        assertThat(history.get(0).getMood()).isEqualTo(MoodType.HAPPY);
    }

    @Test
    @DisplayName("getMoodHistory() — returns empty list when no moods")
    void getMoodHistory_empty() {
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(testUser));
        when(moodRepository.findByUserIdOrderByDateDesc(1L)).thenReturn(List.of());

        List<MoodResponse> history = moodService.getMoodHistory("test@example.com");
        assertThat(history).isEmpty();
    }

    // ─── getMoodAnalytics ──────────────────────────────────────────────────────

    @Test
    @DisplayName("getMoodAnalytics() — returns analytics map with expected keys")
    void getMoodAnalytics_returnsMap() {
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(testUser));
        when(moodRepository.findAverageStressLevelByUserId(1L)).thenReturn(4.5);
        when(moodRepository.countMoodsByTypeForUser(1L)).thenReturn(List.of());
        when(moodRepository.findByUserId(1L)).thenReturn(List.of(testMood));

        Map<String, Object> analytics = moodService.getMoodAnalytics("test@example.com");

        assertThat(analytics).containsKeys("averageStressLevel", "moodDistribution",
                "totalEntries", "stressInterpretation");
        assertThat(analytics.get("totalEntries")).isEqualTo(1);
    }

    @Test
    @DisplayName("getMoodAnalytics() — stress interpretation: Low when avg <= 3")
    void getMoodAnalytics_lowStress_interpretation() {
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(testUser));
        when(moodRepository.findAverageStressLevelByUserId(1L)).thenReturn(2.0);
        when(moodRepository.countMoodsByTypeForUser(1L)).thenReturn(List.of());
        when(moodRepository.findByUserId(1L)).thenReturn(List.of(testMood));

        Map<String, Object> analytics = moodService.getMoodAnalytics("test@example.com");
        assertThat(analytics.get("stressInterpretation").toString()).contains("Low Stress");
    }

    @Test
    @DisplayName("getMoodAnalytics() — stress interpretation: High when avg > 6")
    void getMoodAnalytics_highStress_interpretation() {
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(testUser));
        when(moodRepository.findAverageStressLevelByUserId(1L)).thenReturn(8.0);
        when(moodRepository.countMoodsByTypeForUser(1L)).thenReturn(List.of());
        when(moodRepository.findByUserId(1L)).thenReturn(List.of(testMood));

        Map<String, Object> analytics = moodService.getMoodAnalytics("test@example.com");
        assertThat(analytics.get("stressInterpretation").toString()).contains("High Stress");
    }
}
