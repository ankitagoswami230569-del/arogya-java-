package com.arogya.service;

import com.arogya.dto.AuthResponse;
import com.arogya.dto.LoginRequest;
import com.arogya.dto.RegisterRequest;
import com.arogya.entity.User;
import com.arogya.entity.enums.Role;
import com.arogya.exception.DuplicateEmailException;
import com.arogya.repository.UserRepository;
import com.arogya.security.jwt.JwtService;
import com.arogya.service.impl.AuthServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for AuthServiceImpl.
 * Uses Mockito — no Spring context, no database.
 */
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private JwtService jwtService;
    @Mock private AuthenticationManager authenticationManager;
    @Mock private UserDetailsService userDetailsService;
    @Mock private JavaMailSender mailSender;

    @InjectMocks
    private AuthServiceImpl authService;

    private RegisterRequest registerRequest;
    private User savedUser;

    @BeforeEach
    void setUp() {
        registerRequest = new RegisterRequest();
        registerRequest.setName("Test User");
        registerRequest.setEmail("test@example.com");
        registerRequest.setPassword("password123");
        registerRequest.setRole(Role.USER);

        savedUser = User.builder()
                .id(1L)
                .name("Test User")
                .email("test@example.com")
                .password("hashed_password")
                .role(Role.USER)
                .build();
    }

    // ─── Register Tests ────────────────────────────────────────────────────────

    @Test
    @DisplayName("register() — success: returns token and user info")
    void register_success() {
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("hashed_password");
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        UserDetails mockDetails = new org.springframework.security.core.userdetails.User(
                "test@example.com", "hashed_password", List.of());
        when(userDetailsService.loadUserByUsername(anyString())).thenReturn(mockDetails);
        when(jwtService.generateToken(any(UserDetails.class))).thenReturn("mock.jwt.token");

        AuthResponse response = authService.register(registerRequest);

        assertThat(response).isNotNull();
        assertThat(response.getToken()).isEqualTo("mock.jwt.token");
        assertThat(response.getEmail()).isEqualTo("test@example.com");
        assertThat(response.getRole()).isEqualTo(Role.USER);
        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("register() — throws DuplicateEmailException when email already exists")
    void register_duplicateEmail_throwsException() {
        when(userRepository.existsByEmail("test@example.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(registerRequest))
                .isInstanceOf(DuplicateEmailException.class)
                .hasMessageContaining("test@example.com");

        verify(userRepository, never()).save(any());
    }

    // ─── Login Tests ───────────────────────────────────────────────────────────

    @Test
    @DisplayName("login() — success: authenticates and returns JWT")
    void login_success() {
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setEmail("test@example.com");
        loginRequest.setPassword("password123");

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(null); // authentication passes
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(savedUser));

        UserDetails mockDetails = new org.springframework.security.core.userdetails.User(
                "test@example.com", "hashed_password", List.of());
        when(userDetailsService.loadUserByUsername(anyString())).thenReturn(mockDetails);
        when(jwtService.generateToken(any(UserDetails.class))).thenReturn("mock.jwt.token");

        AuthResponse response = authService.login(loginRequest);

        assertThat(response.getToken()).isEqualTo("mock.jwt.token");
        assertThat(response.getEmail()).isEqualTo("test@example.com");
    }

    @Test
    @DisplayName("login() — throws ResourceNotFoundException when user not found after auth")
    void login_userNotFound_throwsException() {
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setEmail("ghost@example.com");
        loginRequest.setPassword("password");

        when(authenticationManager.authenticate(any())).thenReturn(null);
        when(userRepository.findByEmail("ghost@example.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(loginRequest))
                .isInstanceOf(com.arogya.exception.ResourceNotFoundException.class);
    }
}
