package com.arogya.entity;

import com.arogya.entity.enums.TestType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Assessment entity for mental health self-assessment tests.
 * Score Logic: 0-5 = Normal, 6-10 = Mild Stress, 11-15 = High Stress
 */
@Entity
@Table(name = "assessments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Assessment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Integer score;

    @Column(nullable = false)
    private String result; // Normal / Mild Stress / High Stress

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TestType testType;

    @CreationTimestamp
    private LocalDateTime submittedAt;

    // Many assessments belong to one user
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
}
