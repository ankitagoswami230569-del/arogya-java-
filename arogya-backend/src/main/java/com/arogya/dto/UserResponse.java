package com.arogya.dto;

import com.arogya.entity.enums.Gender;
import com.arogya.entity.enums.Role;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * DTO for user profile response (no password exposed).
 */
@Data
@Builder
public class UserResponse {
    private Long id;
    private String name;
    private String email;
    private Role role;
    private Integer age;
    private Gender gender;
    private LocalDateTime createdAt;
}
