package com.arogya.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.List;

/**
 * CommunityPost entity for anonymous community support forum.
 */
@Entity
@Table(name = "community_posts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CommunityPost {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, length = 2000)
    private String content;

    // Anonymous display name (user can choose to be anonymous)
    private String anonymousName;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @Builder.Default
    private Integer likesCount = 0;

    @Builder.Default
    private Integer reportsCount = 0;

    // Author of the post (can be anonymous in display but tracked internally)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    // Comments on this post
    @OneToMany(mappedBy = "post", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Comment> comments;
}
