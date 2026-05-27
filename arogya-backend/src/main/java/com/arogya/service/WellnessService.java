package com.arogya.service;

import com.arogya.dto.WellnessRequest;
import com.arogya.dto.WellnessResponse;
import com.arogya.entity.enums.WellnessCategory;

import java.util.List;

/**
 * Service interface for wellness content management.
 */
public interface WellnessService {

    List<WellnessResponse> getAllWellnessContent();

    List<WellnessResponse> getByCategory(WellnessCategory category);

    WellnessResponse addWellnessContent(WellnessRequest request);

    void deleteWellnessContent(Long id);
}
