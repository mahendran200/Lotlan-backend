package com.erp.erp_backend.auth.service;

import com.erp.erp_backend.auth.dto.LoginRequest;
import com.erp.erp_backend.auth.dto.LoginResponse;
import com.erp.erp_backend.auth.dto.RefreshTokenRequest;
import com.erp.erp_backend.auth.dto.RegisterRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    @Override
    public LoginResponse login(LoginRequest request) {
        return new LoginResponse();
    }

    @Override
    public String register(RegisterRequest request) {
        return "User Registered Successfully";
    }

    @Override
    public LoginResponse refreshToken(RefreshTokenRequest request) {
        return new LoginResponse();
    }

}