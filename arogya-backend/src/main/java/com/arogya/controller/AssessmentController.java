package com.arogya.controller;

import com.arogya.dto.AssessmentRequest;
import com.arogya.dto.AssessmentResponse;
import com.arogya.service.AssessmentService;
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

/**
 * REST controller for mental health assessment endpoints.
 */
@RestController
@RequestMapping("/assessment")
@RequiredArgsConstructor
@Tag(name = "Assessment", description = "Mental health self-assessment APIs")
@SecurityRequirement(name = "bearerAuth")
public class AssessmentController {

    private final AssessmentService assessmentService;

    // POST /assessment/submit
    @PostMapping("/submit")
    @Operation(summary = "Submit a mental health assessment")
    public ResponseEntity<AssessmentResponse> submitAssessment(
            @Valid @RequestBody AssessmentRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(assessmentService.submitAssessment(request, userDetails.getUsername()));
    }

    // GET /assessment/history
    @GetMapping("/history")
    @Operation(summary = "Get assessment history for the logged-in user")
    public ResponseEntity<List<AssessmentResponse>> getHistory(
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(assessmentService.getAssessmentHistory(userDetails.getUsername()));
    }
}
