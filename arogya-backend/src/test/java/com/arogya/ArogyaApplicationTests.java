package com.arogya;

import com.arogya.util.AppConstants;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Basic smoke tests for the AROGYA application.
 *
 * For full integration tests, configure a test database in
 * src/test/resources/application-test.properties
 */
@SpringBootTest
@ActiveProfiles("test")
class ArogyaApplicationTests {

    @Test
    void contextLoads() {
        // Verifies the Spring application context starts without errors
    }

    @Test
    void assessmentScoreThresholds_areCorrect() {
        // Normal: 0-5
        assertTrue(3 <= AppConstants.SCORE_NORMAL_MAX);
        // Mild: 6-10
        assertTrue(8 > AppConstants.SCORE_NORMAL_MAX && 8 <= AppConstants.SCORE_MILD_MAX);
        // High: 11-15
        assertTrue(12 > AppConstants.SCORE_MILD_MAX && 12 <= AppConstants.SCORE_HIGH_MAX);
    }

    @Test
    void resultLabels_areNotBlank() {
        assertFalse(AppConstants.RESULT_NORMAL.isBlank());
        assertFalse(AppConstants.RESULT_MILD.isBlank());
        assertFalse(AppConstants.RESULT_HIGH.isBlank());
    }
}
