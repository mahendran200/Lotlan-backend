package com.erp.erp_backend.auth.service;

import com.erp.erp_backend.auth.dto.LoginRequest;
import com.erp.erp_backend.auth.dto.LoginResponse;
import com.erp.erp_backend.auth.dto.RefreshTokenRequest;
import com.erp.erp_backend.auth.dto.RegisterRequest;
import com.erp.erp_backend.user.dto.UserResponse;

public interface AuthService {
    LoginResponse login(LoginRequest request);
    UserResponse register(RegisterRequest request, Long createdByUserId);
    LoginResponse refreshToken(RefreshTokenRequest request);
    void logout(Long userId);
}
