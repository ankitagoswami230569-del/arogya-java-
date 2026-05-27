package com.arogya.service.impl;

import com.arogya.dto.MoodRequest;
import com.arogya.dto.MoodResponse;
import com.arogya.entity.Mood;
import com.arogya.entity.User;
import com.arogya.exception.ResourceNotFoundException;
import com.arogya.repository.MoodRepository;
import com.arogya.repository.UserRepository;
import com.arogya.service.MoodService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Implementation of MoodService.
 * Handles mood tracking, history, and analytics.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class MoodServiceImpl implements MoodService {

    private final MoodRepository moodRepository;
    private final UserRepository userRepository;

    // ─── Add daily mood entry ──────────────────────────────────────────────────
    @Override
    public MoodResponse addMood(MoodRequest request, String email) {
        User user = getUserByEmail(email);

        Mood mood = Mood.builder()
                .mood(request.getMood())
                .note(request.getNote())
                .date(request.getDate() != null ? request.getDate() : LocalDate.now())
                .stressLevel(request.getStressLevel())
                .user(user)
                .build();

        Mood saved = moodRepository.save(mood);
        log.info("Mood added for user: {}", email);
        return mapToResponse(saved);
    }

    // ─── Get mood history for a user ───────────────────────────────────────────
    @Override
    public List<MoodResponse> getMoodHistory(String email) {
        User user = getUserByEmail(email);
        return moodRepository.findByUserIdOrderByDateDesc(user.getId())
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // ─── Get mood analytics ────────────────────────────────────────────────────
    @Override
    public Map<String, Object> getMoodAnalytics(String email) {
        User user = getUserByEmail(email);
        Long userId = user.getId();

        Map<String, Object> analytics = new HashMap<>();

        // Average stress level
        Double avgStress = moodRepository.findAverageStressLevelByUserId(userId);
        analytics.put("averageStressLevel", avgStress != null ? Math.round(avgStress * 10.0) / 10.0 : 0);

        // Mood distribution (count per mood type)
        List<Object[]> moodCounts = moodRepository.countMoodsByTypeForUser(userId);
        Map<String, Long> moodDistribution = new HashMap<>();
        for (Object[] row : moodCounts) {
            moodDistribution.put(row[0].toString(), (Long) row[1]);
        }
        analytics.put("moodDistribution", moodDistribution);

        // Total entries
        analytics.put("totalEntries", moodRepository.findByUserId(userId).size());

        // Stress level interpretation
        String stressInterpretation;
        if (avgStress == null || avgStress <= 3) {
            stressInterpretation = "Low Stress - You're doing great!";
        } else if (avgStress <= 6) {
            stressInterpretation = "Moderate Stress - Consider relaxation techniques.";
        } else {
            stressInterpretation = "High Stress - Please consider speaking with a counselor.";
        }
        analytics.put("stressInterpretation", stressInterpretation);

        return analytics;
    }

    // ─── Helper: Get user by email ─────────────────────────────────────────────
    private User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));
    }

    // ─── Helper: Map Mood entity to MoodResponse DTO ──────────────────────────
    private MoodResponse mapToResponse(Mood mood) {
        return MoodResponse.builder()
                .id(mood.getId())
                .mood(mood.getMood())
                .note(mood.getNote())
                .date(mood.getDate())
                .stressLevel(mood.getStressLevel())
                .createdAt(mood.getCreatedAt())
                .userId(mood.getUser().getId())
                .userName(mood.getUser().getName())
                .build();
    }
}
