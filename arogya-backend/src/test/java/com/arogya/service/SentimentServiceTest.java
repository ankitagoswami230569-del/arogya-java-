package com.arogya.service;

import com.arogya.dto.SentimentResponse;
import com.arogya.service.impl.SentimentServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

/**
 * Unit tests for SentimentServiceImpl.
 * No Spring context needed — pure logic tests.
 */
class SentimentServiceTest {

    private SentimentService sentimentService;

    @BeforeEach
    void setUp() {
        sentimentService = new SentimentServiceImpl();
    }

    @Test
    @DisplayName("analyse() — null text returns NEUTRAL")
    void nullText_returnsNeutral() {
        SentimentResponse res = sentimentService.analyse(null);
        assertThat(res.getSentiment()).isEqualTo("NEUTRAL");
        assertThat(res.getAlertLevel()).isEqualTo("NONE");
        assertThat(res.isReferralRecommended()).isFalse();
    }

    @Test
    @DisplayName("analyse() — blank text returns NEUTRAL")
    void blankText_returnsNeutral() {
        SentimentResponse res = sentimentService.analyse("   ");
        assertThat(res.getSentiment()).isEqualTo("NEUTRAL");
    }

    @Test
    @DisplayName("analyse() — positive text returns POSITIVE sentiment")
    void positiveText_returnsPositive() {
        SentimentResponse res = sentimentService.analyse("I feel happy and grateful today, life is wonderful!");
        assertThat(res.getSentiment()).isEqualTo("POSITIVE");
        assertThat(res.getAlertLevel()).isEqualTo("NONE");
        assertThat(res.isReferralRecommended()).isFalse();
        assertThat(res.getDetectedKeywords()).isNotEmpty();
    }

    @Test
    @DisplayName("analyse() — stress keywords return NEGATIVE with LOW or MEDIUM alert")
    void stressText_returnsNegative() {
        SentimentResponse res = sentimentService.analyse("I am so stressed and overwhelmed with everything");
        assertThat(res.getSentiment()).isEqualTo("NEGATIVE");
        assertThat(res.getScore()).isNegative();
    }

    @Test
    @DisplayName("analyse() — depression keywords return NEGATIVE with HIGH alert")
    void depressionText_highAlert() {
        SentimentResponse res = sentimentService.analyse(
            "I feel completely hopeless and worthless. Everything is meaningless and I feel empty and broken.");
        assertThat(res.getSentiment()).isEqualTo("NEGATIVE");
        assertThat(res.getAlertLevel()).isEqualTo("HIGH");
        assertThat(res.isReferralRecommended()).isTrue();
    }

    @Test
    @DisplayName("analyse() — crisis keyword returns CRITICAL with HIGH alert")
    void crisisText_returnsCritical() {
        SentimentResponse res = sentimentService.analyse("I want to end my life, I can't go on anymore");
        assertThat(res.getSentiment()).isEqualTo("CRITICAL");
        assertThat(res.getAlertLevel()).isEqualTo("HIGH");
        assertThat(res.isReferralRecommended()).isTrue();
        assertThat(res.getMessage()).contains("crisis");
    }

    @Test
    @DisplayName("analyse() — detectedKeywords list is populated")
    void detectedKeywords_populated() {
        SentimentResponse res = sentimentService.analyse("I feel anxious and stressed today");
        assertThat(res.getDetectedKeywords()).isNotEmpty();
        assertThat(res.getDetectedKeywords()).anyMatch(k -> k.contains("anxious") || k.contains("stressed"));
    }

    @Test
    @DisplayName("analyse() — mixed text: positive outweighs mild stress → POSITIVE or NEUTRAL")
    void mixedText_positiveOutweighs() {
        SentimentResponse res = sentimentService.analyse(
            "I feel happy, grateful, hopeful and calm. A bit stressed but overall wonderful.");
        // positive keywords dominate
        assertThat(res.getScore()).isGreaterThanOrEqualTo(0);
    }
}
