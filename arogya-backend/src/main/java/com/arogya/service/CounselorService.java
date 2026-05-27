package com.arogya.service;

import com.arogya.dto.CounselorRequest;
import com.arogya.dto.CounselorResponse;

import java.util.List;

/**
 * Service interface for counselor management.
 */
public interface CounselorService {

    CounselorResponse addCounselor(CounselorRequest request);

    List<CounselorResponse> getAllCounselors();

    List<CounselorResponse> getCounselorsBySpecialization(String specialization);

    CounselorResponse getCounselorById(Long id);
}
