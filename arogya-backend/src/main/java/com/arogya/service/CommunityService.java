package com.arogya.service;

import com.arogya.dto.CommentRequest;
import com.arogya.dto.CommentResponse;
import com.arogya.dto.PostRequest;
import com.arogya.dto.PostResponse;

import java.util.List;

/**
 * Service interface for community forum operations.
 */
public interface CommunityService {

    PostResponse createPost(PostRequest request, String email);

    CommentResponse addComment(CommentRequest request, String email);

    PostResponse likePost(Long postId);

    PostResponse reportPost(Long postId);

    List<PostResponse> getAllPosts();

    PostResponse getPostById(Long postId);
}
