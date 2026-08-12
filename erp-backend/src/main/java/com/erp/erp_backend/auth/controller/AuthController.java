package com.erp.erp_backend.auth.controller;

import com.erp.erp_backend.auth.dto.LoginRequest;
import com.erp.erp_backend.auth.dto.LoginResponse;
import com.erp.erp_backend.auth.dto.RefreshTokenRequest;
import com.erp.erp_backend.auth.dto.RegisterRequest;
import com.erp.erp_backend.auth.service.AuthService;
import com.erp.erp_backend.common.constants.AppConstants;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(AppConstants.AUTH_API)
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public LoginResponse login(@RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/register")
    public String register(@RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/refresh-token")
    public LoginResponse refreshToken(@RequestBody RefreshTokenRequest request) {
        return authService.refreshToken(request);
    }

}