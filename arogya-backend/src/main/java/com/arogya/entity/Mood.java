package com.arogya.entity;

import com.arogya.entity.enums.MoodType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Mood entity to track daily emotional state of users.
 */
@Entity
@Table(name = "moods")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Mood {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MoodType mood;

    @Column(length = 500)
    private String note;

    private LocalDate date;

    // Stress level from 1 (low) to 10 (high)
    @Column(nullable = false)
    private Integer stressLevel;

    @CreationTimestamp
    private LocalDateTime createdAt;

    // Many moods belong to one user
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
}
