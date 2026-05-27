package com.arogya.service;

import com.arogya.dto.SentimentResponse;

/**
 * Service interface for keyword-based sentiment analysis.
 * Analyses user-submitted text (mood notes, community posts)
 * and returns a sentiment score + alert level.
 */
public interface SentimentService {

    SentimentResponse analyse(String text);
}
