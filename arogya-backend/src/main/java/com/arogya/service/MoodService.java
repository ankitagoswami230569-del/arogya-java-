package com.arogya.service;

import com.arogya.dto.MoodRequest;
import com.arogya.dto.MoodResponse;

import java.util.List;
import java.util.Map;

/**
 * Service interface for mood tracking operations.
 */
public interface MoodService {

    MoodResponse addMood(MoodRequest request, String email);

    List<MoodResponse> getMoodHistory(String email);

    Map<String, Object> getMoodAnalytics(String email);
}
