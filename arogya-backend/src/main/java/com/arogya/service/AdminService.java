package com.arogya.service;

import com.arogya.dto.AdminStatsResponse;
import com.arogya.dto.PostResponse;
import com.arogya.dto.UserResponse;

import java.util.List;

/**
 * Service interface for admin dashboard operations.
 */
public interface AdminService {

    AdminStatsResponse getDashboardStats();

    List<UserResponse> getAllUsers();

    List<PostResponse> getReportedPosts();

    void deletePost(Long postId);

    void deleteUser(Long userId);
}
