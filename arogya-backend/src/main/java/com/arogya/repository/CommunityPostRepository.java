package com.arogya.repository;

import com.arogya.entity.CommunityPost;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommunityPostRepository extends JpaRepository<CommunityPost, Long> {

    List<CommunityPost> findAllByOrderByCreatedAtDesc();

    List<CommunityPost> findByUserId(Long userId);

    // Posts with high report count for moderation
    List<CommunityPost> findByReportsCountGreaterThanEqual(Integer threshold);
}
