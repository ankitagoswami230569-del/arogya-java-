package com.arogya.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * DTO returned by the sentiment analysis endpoint.
 */
@Data
@Builder
public class SentimentResponse {

    /** Overall sentiment: POSITIVE, NEUTRAL, NEGATIVE, CRITICAL */
    private String sentiment;

    /** Numeric score: positive = good, negative = concerning */
    private int score;

    /** Alert level: NONE, LOW, MEDIUM, HIGH */
    private String alertLevel;

    /** Human-readable message */
    private String message;

    /** Keywords detected in the text */
    private List<String> detectedKeywords;

    /** Whether a counselor referral is recommended */
    private boolean referralRecommended;
}
