package com.arogya.dto;

import com.arogya.entity.enums.Gender;
import com.arogya.entity.enums.Role;
import jakarta.validation.constraints.*;
import lombok.Data;

/**
 * DTO for user registration request.
 */
@Data
public class RegisterRequest {

    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Please provide a valid email address")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 6, max = 100, message = "Password must be at least 6 characters")
    private String password;

    private Role role = Role.USER; // Default role is USER

    @Min(value = 13, message = "Age must be at least 13")
    @Max(value = 120, message = "Age must be realistic")
    private Integer age;

    private Gender gender;
}
