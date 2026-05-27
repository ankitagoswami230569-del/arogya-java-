package com.arogya.controller;

import com.arogya.dto.AdminStatsResponse;
import com.arogya.dto.PostResponse;
import com.arogya.dto.UserResponse;
import com.arogya.service.AdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for admin dashboard endpoints.
 * All endpoints require ADMIN role.
 */
@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin Dashboard", description = "Admin-only management and statistics APIs")
@SecurityRequirement(name = "bearerAuth")
public class AdminController {

    private final AdminService adminService;

    // GET /admin/stats
    @GetMapping("/stats")
    @Operation(summary = "Get dashboard statistics")
    public ResponseEntity<AdminStatsResponse> getDashboardStats() {
        return ResponseEntity.ok(adminService.getDashboardStats());
    }

    // GET /admin/users
    @GetMapping("/users")
    @Operation(summary = "Get all registered users")
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        return ResponseEntity.ok(adminService.getAllUsers());
    }

    // GET /admin/reported-posts
    @GetMapping("/reported-posts")
    @Operation(summary = "Get all reported community posts")
    public ResponseEntity<List<PostResponse>> getReportedPosts() {
        return ResponseEntity.ok(adminService.getReportedPosts());
    }

    // DELETE /admin/post/{id}
    @DeleteMapping("/post/{id}")
    @Operation(summary = "Delete a community post")
    public ResponseEntity<String> deletePost(@PathVariable Long id) {
        adminService.deletePost(id);
        return ResponseEntity.ok("Post deleted successfully.");
    }

    // DELETE /admin/user/{id}
    @DeleteMapping("/user/{id}")
    @Operation(summary = "Delete a user account")
    public ResponseEntity<String> deleteUser(@PathVariable Long id) {
        adminService.deleteUser(id);
        return ResponseEntity.ok("User deleted successfully.");
    }
}
