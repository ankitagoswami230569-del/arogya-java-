package com.arogya.dto;

import lombok.Builder;
import lombok.Data;

/**
 * DTO for admin dashboard statistics.
 */
@Data
@Builder
public class AdminStatsResponse {
    private long totalUsers;
    private long totalCounselors;
    private long totalAppointments;
    private long pendingAppointments;
    private long approvedAppointments;
    private long totalPosts;
    private long reportedPosts;
    private long totalAssessments;
}
