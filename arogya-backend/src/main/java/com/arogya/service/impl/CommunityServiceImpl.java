package com.arogya.service.impl;

import com.arogya.dto.CommentRequest;
import com.arogya.dto.CommentResponse;
import com.arogya.dto.PostRequest;
import com.arogya.dto.PostResponse;
import com.arogya.entity.Comment;
import com.arogya.entity.CommunityPost;
import com.arogya.entity.User;
import com.arogya.exception.ResourceNotFoundException;
import com.arogya.repository.CommentRepository;
import com.arogya.repository.CommunityPostRepository;
import com.arogya.repository.UserRepository;
import com.arogya.service.CommunityService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of CommunityService.
 * Handles anonymous posts, comments, likes, and reports.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class CommunityServiceImpl implements CommunityService {

    private final CommunityPostRepository postRepository;
    private final CommentRepository commentRepository;
    private final UserRepository userRepository;

    // ─── Create a community post ───────────────────────────────────────────────
    @Override
    public PostResponse createPost(PostRequest request, String email) {
        User user = getUserByEmail(email);

        CommunityPost post = CommunityPost.builder()
                .title(request.getTitle())
                .content(request.getContent())
                .anonymousName(request.getAnonymousName())
                .user(user)
                .likesCount(0)
                .reportsCount(0)
                .build();

        CommunityPost saved = postRepository.save(post);
        log.info("Community post created by user: {}", email);
        return mapToResponse(saved);
    }

    // ─── Add a comment to a post ───────────────────────────────────────────────
    @Override
    public CommentResponse addComment(CommentRequest request, String email) {
        User user = getUserByEmail(email);
        CommunityPost post = postRepository.findById(request.getPostId())
                .orElseThrow(() -> new ResourceNotFoundException("Post", "id", request.getPostId()));

        Comment comment = Comment.builder()
                .content(request.getContent())
                .post(post)
                .user(user)
                .build();

        Comment saved = commentRepository.save(comment);
        log.info("Comment added to post {} by user {}", request.getPostId(), email);
        return mapCommentToResponse(saved);
    }

    // ─── Like a post ───────────────────────────────────────────────────────────
    @Override
    public PostResponse likePost(Long postId) {
        CommunityPost post = postRepository.findById(postId)
                .orElseThrow(() -> new ResourceNotFoundException("Post", "id", postId));
        post.setLikesCount(post.getLikesCount() + 1);
        return mapToResponse(postRepository.save(post));
    }

    // ─── Report a post ─────────────────────────────────────────────────────────
    @Override
    public PostResponse reportPost(Long postId) {
        CommunityPost post = postRepository.findById(postId)
                .orElseThrow(() -> new ResourceNotFoundException("Post", "id", postId));
        post.setReportsCount(post.getReportsCount() + 1);
        log.warn("Post {} reported. Total reports: {}", postId, post.getReportsCount() + 1);
        return mapToResponse(postRepository.save(post));
    }

    // ─── Get all posts ─────────────────────────────────────────────────────────
    @Override
    public List<PostResponse> getAllPosts() {
        return postRepository.findAllByOrderByCreatedAtDesc()
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    // ─── Get post by ID ────────────────────────────────────────────────────────
    @Override
    public PostResponse getPostById(Long postId) {
        CommunityPost post = postRepository.findById(postId)
                .orElseThrow(() -> new ResourceNotFoundException("Post", "id", postId));
        return mapToResponse(post);
    }

    // ─── Helper: Get user by email ─────────────────────────────────────────────
    private User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));
    }

    // ─── Helper: Map CommunityPost to PostResponse DTO ────────────────────────
    private PostResponse mapToResponse(CommunityPost post) {
        // Determine display name: use anonymousName if set, else real name
        String authorName = (post.getAnonymousName() != null && !post.getAnonymousName().isBlank())
                ? post.getAnonymousName()
                : (post.getUser() != null ? post.getUser().getName() : "Anonymous");

        List<CommentResponse> comments = commentRepository.findByPostIdOrderByCreatedAtAsc(post.getId())
                .stream().map(this::mapCommentToResponse).collect(Collectors.toList());

        return PostResponse.builder()
                .id(post.getId())
                .title(post.getTitle())
                .content(post.getContent())
                .anonymousName(post.getAnonymousName())
                .createdAt(post.getCreatedAt())
                .likesCount(post.getLikesCount())
                .reportsCount(post.getReportsCount())
                .userId(post.getUser() != null ? post.getUser().getId() : null)
                .authorName(authorName)
                .comments(comments)
                .build();
    }

    // ─── Helper: Map Comment to CommentResponse DTO ───────────────────────────
    private CommentResponse mapCommentToResponse(Comment comment) {
        return CommentResponse.builder()
                .id(comment.getId())
                .content(comment.getContent())
                .createdAt(comment.getCreatedAt())
                .postId(comment.getPost().getId())
                .userId(comment.getUser().getId())
                .userName(comment.getUser().getName())
                .build();
    }
}
