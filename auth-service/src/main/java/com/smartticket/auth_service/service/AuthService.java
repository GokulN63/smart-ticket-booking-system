package com.smartticket.auth_service.service;

import com.smartticket.auth_service.dto.request.LoginRequest;
import com.smartticket.auth_service.dto.request.RegisterRequest;
import com.smartticket.auth_service.dto.response.AuthResponse;
import com.smartticket.auth_service.dto.response.UserResponse;

public interface AuthService {

    UserResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);

    UserResponse getCurrentUser(String email);
}