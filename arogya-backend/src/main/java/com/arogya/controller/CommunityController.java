package com.arogya.controller;

import com.arogya.dto.CommentRequest;
import com.arogya.dto.CommentResponse;
import com.arogya.dto.PostRequest;
import com.arogya.dto.PostResponse;
import com.arogya.service.CommunityService;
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
 * REST controller for community forum endpoints.
 */
@RestController
@RequestMapping("/community")
@RequiredArgsConstructor
@Tag(name = "Community", description = "Anonymous community support forum APIs")
@SecurityRequirement(name = "bearerAuth")
public class CommunityController {

    private final CommunityService communityService;

    // POST /community/post
    @PostMapping("/post")
    @Operation(summary = "Create an anonymous community post")
    public ResponseEntity<PostResponse> createPost(
            @Valid @RequestBody PostRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(communityService.createPost(request, userDetails.getUsername()));
    }

    // POST /community/comment
    @PostMapping("/comment")
    @Operation(summary = "Add a comment to a post")
    public ResponseEntity<CommentResponse> addComment(
            @Valid @RequestBody CommentRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(communityService.addComment(request, userDetails.getUsername()));
    }

    // PUT /community/like/{id}
    @PutMapping("/like/{id}")
    @Operation(summary = "Like a community post")
    public ResponseEntity<PostResponse> likePost(@PathVariable Long id) {
        return ResponseEntity.ok(communityService.likePost(id));
    }

    // PUT /community/report/{id}
    @PutMapping("/report/{id}")
    @Operation(summary = "Report a community post for abuse")
    public ResponseEntity<PostResponse> reportPost(@PathVariable Long id) {
        return ResponseEntity.ok(communityService.reportPost(id));
    }

    // GET /community/all
    @GetMapping("/all")
    @Operation(summary = "Get all community posts")
    public ResponseEntity<List<PostResponse>> getAllPosts() {
        return ResponseEntity.ok(communityService.getAllPosts());
    }

    // GET /community/{id}
    @GetMapping("/{id}")
    @Operation(summary = "Get a specific post by ID")
    public ResponseEntity<PostResponse> getPostById(@PathVariable Long id) {
        return ResponseEntity.ok(communityService.getPostById(id));
    }
}
