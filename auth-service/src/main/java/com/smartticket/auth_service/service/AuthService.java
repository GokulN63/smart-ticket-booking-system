package com.smartticket.auth_service.service;

import com.smartticket.auth_service.dto.request.*;
import com.smartticket.auth_service.dto.response.*;

public interface AuthService {

    UserResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);

    UserResponse getCurrentUser(String email);
}