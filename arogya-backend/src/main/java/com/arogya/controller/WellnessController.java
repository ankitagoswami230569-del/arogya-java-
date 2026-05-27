package com.arogya.controller;

import com.arogya.dto.WellnessRequest;
import com.arogya.dto.WellnessResponse;
import com.arogya.entity.enums.WellnessCategory;
import com.arogya.service.WellnessService;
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
 * REST controller for wellness content.
 * Public: GET /wellness/all, GET /wellness/category/{type}
 * Admin:  POST /wellness/add, DELETE /wellness/{id}
 */
@RestController
@RequestMapping("/wellness")
@RequiredArgsConstructor
@Tag(name = "Wellness", description = "Wellness tips, meditation, and breathing exercises APIs")
public class WellnessController {

    private final WellnessService wellnessService;

    // GET /wellness/all  — public
    @GetMapping("/all")
    @Operation(summary = "Get all wellness content (public)")
    public ResponseEntity<List<WellnessResponse>> getAllWellness() {
        return ResponseEntity.ok(wellnessService.getAllWellnessContent());
    }

    // GET /wellness/category/{type}  — public
    @GetMapping("/category/{type}")
    @Operation(summary = "Get wellness content by category: MEDITATION | BREATHING | MOTIVATION | SLEEP")
    public ResponseEntity<List<WellnessResponse>> getByCategory(@PathVariable WellnessCategory type) {
        return ResponseEntity.ok(wellnessService.getByCategory(type));
    }

    // POST /wellness/add  — Admin only
    @PostMapping("/add")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Add new wellness content (Admin only)")
    public ResponseEntity<WellnessResponse> addWellness(@Valid @RequestBody WellnessRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(wellnessService.addWellnessContent(request));
    }

    // DELETE /wellness/{id}  — Admin only
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Delete wellness content (Admin only)")
    public ResponseEntity<String> deleteWellness(@PathVariable Long id) {
        wellnessService.deleteWellnessContent(id);
        return ResponseEntity.ok("Wellness content deleted successfully.");
    }
}
