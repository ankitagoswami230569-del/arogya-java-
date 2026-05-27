package com.arogya.controller;

import com.arogya.dto.CounselorRequest;
import com.arogya.dto.CounselorResponse;
import com.arogya.service.CounselorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for counselor management endpoints.
 */
@RestController
@RequestMapping("/counselor")
@RequiredArgsConstructor
@Tag(name = "Counselors", description = "Counselor listing and management APIs")
@SecurityRequirement(name = "bearerAuth")
public class CounselorController {

    private final CounselorService counselorService;

    // GET /counselor/all
    @GetMapping("/all")
    @Operation(summary = "Get all counselors")
    public ResponseEntity<List<CounselorResponse>> getAllCounselors() {
        return ResponseEntity.ok(counselorService.getAllCounselors());
    }

    // GET /counselor/{id}
    @GetMapping("/{id}")
    @Operation(summary = "Get counselor by ID")
    public ResponseEntity<CounselorResponse> getCounselorById(@PathVariable Long id) {
        return ResponseEntity.ok(counselorService.getCounselorById(id));
    }

    // GET /counselor/search?specialization=anxiety
    @GetMapping("/search")
    @Operation(summary = "Search counselors by specialization")
    public ResponseEntity<List<CounselorResponse>> searchBySpecialization(
            @RequestParam String specialization) {
        return ResponseEntity.ok(counselorService.getCounselorsBySpecialization(specialization));
    }

    // POST /counselor/add (Admin only)
    @PostMapping("/add")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Add a counselor profile (Admin only)")
    public ResponseEntity<CounselorResponse> addCounselor(@Valid @RequestBody CounselorRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(counselorService.addCounselor(request));
    }
}
