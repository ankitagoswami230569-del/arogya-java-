package com.arogya.controller;

import com.arogya.dto.MoodRequest;
import com.arogya.dto.MoodResponse;
import com.arogya.service.MoodService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST controller for mood tracking endpoints.
 */
@RestController
@RequestMapping("/mood")
@RequiredArgsConstructor
@Tag(name = "Mood Tracker", description = "Daily mood tracking and analytics APIs")
@SecurityRequirement(name = "bearerAuth")
public class MoodController {

    private final MoodService moodService;

    // POST /mood/add
    @PostMapping("/add")
    @Operation(summary = "Add a daily mood entry")
    public ResponseEntity<MoodResponse> addMood(
            @Valid @RequestBody MoodRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(moodService.addMood(request, userDetails.getUsername()));
    }

    // GET /mood/history
    @GetMapping("/history")
    @Operation(summary = "Get mood history for the logged-in user")
    public ResponseEntity<List<MoodResponse>> getMoodHistory(
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(moodService.getMoodHistory(userDetails.getUsername()));
    }

    // GET /mood/analytics
    @GetMapping("/analytics")
    @Operation(summary = "Get mood analytics and stress level summary")
    public ResponseEntity<Map<String, Object>> getMoodAnalytics(
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(moodService.getMoodAnalytics(userDetails.getUsername()));
    }
}
