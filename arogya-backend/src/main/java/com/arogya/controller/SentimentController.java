package com.arogya.controller;

import com.arogya.dto.SentimentResponse;
import com.arogya.service.SentimentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * REST controller for sentiment analysis.
 * Analyses text for stress, depression, and crisis signals.
 */
@RestController
@RequestMapping("/sentiment")
@RequiredArgsConstructor
@Tag(name = "Sentiment Analysis", description = "Keyword-based mental health sentiment analysis")
@SecurityRequirement(name = "bearerAuth")
public class SentimentController {

    private final SentimentService sentimentService;

    /**
     * POST /sentiment/analyse
     * Body: { "text": "I feel really hopeless and overwhelmed..." }
     */
    @PostMapping("/analyse")
    @Operation(summary = "Analyse text for mental health sentiment and stress signals")
    public ResponseEntity<SentimentResponse> analyse(@RequestBody Map<String, String> body) {
        String text = body.getOrDefault("text", "");
        return ResponseEntity.ok(sentimentService.analyse(text));
    }
}
