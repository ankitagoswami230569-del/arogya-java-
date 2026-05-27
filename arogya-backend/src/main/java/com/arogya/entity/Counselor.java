package com.arogya.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * Counselor entity extending user profile with professional details.
 */
@Entity
@Table(name = "counselors")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Counselor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String specialization;

    @Column(nullable = false)
    private Integer experience; // years of experience

    private String availability; // e.g., "Mon-Fri 9AM-5PM"

    // One counselor profile linked to one user account
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;
}
