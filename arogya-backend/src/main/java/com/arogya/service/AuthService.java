package com.arogya.service;

import com.arogya.dto.AuthResponse;
import com.arogya.dto.ForgotPasswordRequest;
import com.arogya.dto.LoginRequest;
import com.arogya.dto.RegisterRequest;

/**
 * Service interface for authentication operations.
 */
public interface AuthService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);

    String forgotPassword(ForgotPasswordRequest request);
}
