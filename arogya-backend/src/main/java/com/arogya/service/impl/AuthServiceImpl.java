package com.arogya.service.impl;

import com.arogya.dto.AuthResponse;
import com.arogya.dto.ForgotPasswordRequest;
import com.arogya.dto.LoginRequest;
import com.arogya.dto.RegisterRequest;
import com.arogya.entity.User;
import com.arogya.exception.DuplicateEmailException;
import com.arogya.exception.ResourceNotFoundException;
import com.arogya.repository.UserRepository;
import com.arogya.security.jwt.JwtService;
import com.arogya.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Implementation of AuthService.
 * Handles user registration, login, and password recovery.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;

    @Autowired(required = false)
    private JavaMailSender mailSender;

    // ─── Register new user ─────────────────────────────────────────────────────
    @Override
    public AuthResponse register(RegisterRequest request) {
        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateEmailException(request.getEmail());
        }

        // Build and save user entity
        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword())) // BCrypt hash
                .role(request.getRole() != null ? request.getRole() : com.arogya.entity.enums.Role.USER)
                .age(request.getAge())
                .gender(request.getGender())
                .build();

        User savedUser = userRepository.save(user);
        log.info("New user registered: {}", savedUser.getEmail());

        // Send welcome email (non-blocking, best-effort)
        sendWelcomeEmail(savedUser);

        // Generate JWT token
        UserDetails userDetails = userDetailsService.loadUserByUsername(savedUser.getEmail());
        String token = jwtService.generateToken(userDetails);

        return AuthResponse.builder()
                .token(token)
                .email(savedUser.getEmail())
                .name(savedUser.getName())
                .role(savedUser.getRole())
                .userId(savedUser.getId())
                .message("Registration successful! Welcome to AROGYA.")
                .build();
    }

    // ─── Login existing user ───────────────────────────────────────────────────
    @Override
    public AuthResponse login(LoginRequest request) {
        // Authenticate using Spring Security (throws BadCredentialsException if invalid)
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        // Load user from DB
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", request.getEmail()));

        // Generate JWT token
        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getEmail());
        String token = jwtService.generateToken(userDetails);

        log.info("User logged in: {}", user.getEmail());

        return AuthResponse.builder()
                .token(token)
                .email(user.getEmail())
                .name(user.getName())
                .role(user.getRole())
                .userId(user.getId())
                .message("Login successful!")
                .build();
    }

    // ─── Forgot password ───────────────────────────────────────────────────────
    @Override
    public String forgotPassword(ForgotPasswordRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", request.getEmail()));

        // Generate a temporary password
        String tempPassword = UUID.randomUUID().toString().substring(0, 8);
        user.setPassword(passwordEncoder.encode(tempPassword));
        userRepository.save(user);

        // Send temp password via email
        sendPasswordResetEmail(user.getEmail(), tempPassword);

        log.info("Password reset for user: {}", user.getEmail());
        return "Temporary password sent to your email. Please change it after login.";
    }

    // ─── Send welcome email ────────────────────────────────────────────────────
    private void sendWelcomeEmail(User user) {
        if (mailSender == null) return;
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(user.getEmail());
            message.setSubject("Welcome to AROGYA - Mental Health Support");
            message.setText(
                "Dear " + user.getName() + ",\n\n" +
                "Welcome to AROGYA! We're here to support your mental health journey.\n\n" +
                "Take care,\nThe AROGYA Team"
            );
            mailSender.send(message);
        } catch (Exception e) {
            log.warn("Failed to send welcome email to {}: {}", user.getEmail(), e.getMessage());
        }
    }

    // ─── Send password reset email ─────────────────────────────────────────────
    private void sendPasswordResetEmail(String email, String tempPassword) {
        if (mailSender == null) return;
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(email);
            message.setSubject("AROGYA - Password Reset");
            message.setText(
                "Your temporary password is: " + tempPassword + "\n\n" +
                "Please login and change your password immediately.\n\n" +
                "The AROGYA Team"
            );
            mailSender.send(message);
        } catch (Exception e) {
            log.warn("Failed to send password reset email to {}: {}", email, e.getMessage());
        }
    }
}
