package com.arogya.entity;

import com.arogya.entity.enums.WellnessCategory;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Wellness entity for mental health tips, exercises, and recommendations.
 */
@Entity
@Table(name = "wellness")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Wellness {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, length = 2000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private WellnessCategory category;

    @CreationTimestamp
    private LocalDateTime createdAt;
}
