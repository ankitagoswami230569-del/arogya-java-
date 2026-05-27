package com.arogya.util;

/**
 * Application-wide constants.
 */
public class AppConstants {

    private AppConstants() {}

    // Assessment score thresholds
    public static final int SCORE_NORMAL_MAX    = 5;
    public static final int SCORE_MILD_MAX      = 10;
    public static final int SCORE_HIGH_MAX      = 15;

    public static final String RESULT_NORMAL     = "Normal";
    public static final String RESULT_MILD       = "Mild Stress";
    public static final String RESULT_HIGH       = "High Stress";

    // Report threshold — posts with this many reports get flagged
    public static final int REPORT_THRESHOLD = 3;

    // Pagination defaults
    public static final int DEFAULT_PAGE_SIZE = 20;
}
