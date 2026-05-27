package com.arogya.service.impl;

import com.arogya.dto.SentimentResponse;
import com.arogya.service.SentimentService;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * Keyword-based sentiment analysis service.
 *
 * Scans text for stress, depression, and crisis keywords and
 * returns a structured sentiment result with an alert level.
 *
 * This is a lightweight rule-based approach suitable for
 * production use without external API dependencies.
 * For higher accuracy, integrate with a cloud NLP API
 * (Google Natural Language, AWS Comprehend, etc.).
 */
@Service
public class SentimentServiceImpl implements SentimentService {

    // ─── Keyword dictionaries ──────────────────────────────────────────────────

    /** Critical / crisis keywords — trigger HIGH alert */
    private static final List<String> CRITICAL_KEYWORDS = List.of(
        "suicide", "suicidal", "kill myself", "end my life", "want to die",
        "self harm", "self-harm", "cutting myself", "no reason to live",
        "better off dead", "can't go on"
    );

    /** Depression-related keywords — contribute negative score */
    private static final List<String> DEPRESSION_KEYWORDS = List.of(
        "hopeless", "worthless", "empty", "numb", "depressed", "depression",
        "no point", "meaningless", "can't feel anything", "nothing matters",
        "exhausted", "drained", "broken", "lost", "alone", "isolated",
        "crying", "tears", "dark thoughts", "darkness"
    );

    /** Stress / anxiety keywords — contribute negative score */
    private static final List<String> STRESS_KEYWORDS = List.of(
        "stressed", "stress", "anxious", "anxiety", "panic", "overwhelmed",
        "can't cope", "too much", "pressure", "nervous", "worried", "fear",
        "scared", "terrified", "restless", "tense", "on edge", "burnout"
    );

    /** Positive keywords — contribute positive score */
    private static final List<String> POSITIVE_KEYWORDS = List.of(
        "happy", "grateful", "thankful", "hopeful", "better", "improving",
        "good", "great", "wonderful", "calm", "peaceful", "relaxed",
        "motivated", "excited", "joyful", "loved", "supported", "healing"
    );

    // ─── Main analysis method ──────────────────────────────────────────────────
    @Override
    public SentimentResponse analyse(String text) {
        if (text == null || text.isBlank()) {
            return SentimentResponse.builder()
                    .sentiment("NEUTRAL").score(0).alertLevel("NONE")
                    .message("No text provided for analysis.")
                    .detectedKeywords(Collections.emptyList())
                    .referralRecommended(false)
                    .build();
        }

        String lower = text.toLowerCase();
        List<String> detected = new ArrayList<>();
        int score = 0;

        // ── Check critical keywords first ──────────────────────────────────
        for (String kw : CRITICAL_KEYWORDS) {
            if (lower.contains(kw)) {
                detected.add(kw);
                score -= 10; // heavy penalty
            }
        }

        // ── Depression keywords ────────────────────────────────────────────
        for (String kw : DEPRESSION_KEYWORDS) {
            if (lower.contains(kw)) {
                detected.add(kw);
                score -= 3;
            }
        }

        // ── Stress keywords ────────────────────────────────────────────────
        for (String kw : STRESS_KEYWORDS) {
            if (lower.contains(kw)) {
                detected.add(kw);
                score -= 2;
            }
        }

        // ── Positive keywords ──────────────────────────────────────────────
        for (String kw : POSITIVE_KEYWORDS) {
            if (lower.contains(kw)) {
                detected.add(kw);
                score += 2;
            }
        }

        // ── Determine sentiment and alert level ────────────────────────────
        String sentiment;
        String alertLevel;
        String message;
        boolean referral;

        boolean hasCritical = CRITICAL_KEYWORDS.stream().anyMatch(lower::contains);

        if (hasCritical) {
            sentiment  = "CRITICAL";
            alertLevel = "HIGH";
            message    = "⚠️ Critical distress signals detected. Immediate counselor referral strongly recommended. " +
                         "Crisis helpline: iCall 9152987821.";
            referral   = true;
        } else if (score <= -8) {
            sentiment  = "NEGATIVE";
            alertLevel = "HIGH";
            message    = "Significant distress indicators found. Speaking with a counselor is highly recommended.";
            referral   = true;
        } else if (score <= -4) {
            sentiment  = "NEGATIVE";
            alertLevel = "MEDIUM";
            message    = "Moderate stress or negative emotions detected. Consider wellness exercises or a counselor session.";
            referral   = true;
        } else if (score < 0) {
            sentiment  = "NEGATIVE";
            alertLevel = "LOW";
            message    = "Some negative emotions detected. Try breathing exercises or mood journaling.";
            referral   = false;
        } else if (score == 0) {
            sentiment  = "NEUTRAL";
            alertLevel = "NONE";
            message    = "Text appears neutral. Keep tracking your mood regularly.";
            referral   = false;
        } else {
            sentiment  = "POSITIVE";
            alertLevel = "NONE";
            message    = "Positive emotions detected! Keep nurturing your mental wellness. 🌟";
            referral   = false;
        }

        return SentimentResponse.builder()
                .sentiment(sentiment)
                .score(score)
                .alertLevel(alertLevel)
                .message(message)
                .detectedKeywords(detected)
                .referralRecommended(referral)
                .build();
    }
}
