package com.arogya.service;

import com.arogya.dto.AssessmentRequest;
import com.arogya.dto.AssessmentResponse;

import java.util.List;

/**
 * Service interface for mental health assessment operations.
 */
public interface AssessmentService {

    AssessmentResponse submitAssessment(AssessmentRequest request, String email);

    List<AssessmentResponse> getAssessmentHistory(String email);
}
