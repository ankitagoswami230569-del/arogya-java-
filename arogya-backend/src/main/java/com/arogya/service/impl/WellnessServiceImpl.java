package com.arogya.service.impl;

import com.arogya.dto.WellnessRequest;
import com.arogya.dto.WellnessResponse;
import com.arogya.entity.Wellness;
import com.arogya.entity.enums.WellnessCategory;
import com.arogya.exception.ResourceNotFoundException;
import com.arogya.repository.WellnessRepository;
import com.arogya.service.WellnessService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of WellnessService.
 * Handles wellness content retrieval and admin management.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class WellnessServiceImpl implements WellnessService {

    private final WellnessRepository wellnessRepository;

    // ─── Get all wellness content ──────────────────────────────────────────────
    @Override
    public List<WellnessResponse> getAllWellnessContent() {
        return wellnessRepository.findAllByOrderByCreatedAtDesc()
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    // ─── Get by category ───────────────────────────────────────────────────────
    @Override
    public List<WellnessResponse> getByCategory(WellnessCategory category) {
        return wellnessRepository.findByCategory(category)
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    // ─── Add new wellness content (Admin) ──────────────────────────────────────
    @Override
    public WellnessResponse addWellnessContent(WellnessRequest request) {
        Wellness wellness = Wellness.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .category(request.getCategory())
                .build();
        Wellness saved = wellnessRepository.save(wellness);
        log.info("Wellness content added: {} [{}]", saved.getTitle(), saved.getCategory());
        return mapToResponse(saved);
    }

    // ─── Delete wellness content (Admin) ───────────────────────────────────────
    @Override
    public void deleteWellnessContent(Long id) {
        if (!wellnessRepository.existsById(id)) {
            throw new ResourceNotFoundException("Wellness content", "id", id);
        }
        wellnessRepository.deleteById(id);
        log.info("Wellness content deleted: id={}", id);
    }

    // ─── Helper: Map entity to DTO ─────────────────────────────────────────────
    private WellnessResponse mapToResponse(Wellness w) {
        return WellnessResponse.builder()
                .id(w.getId())
                .title(w.getTitle())
                .description(w.getDescription())
                .category(w.getCategory())
                .createdAt(w.getCreatedAt())
                .build();
    }
}
