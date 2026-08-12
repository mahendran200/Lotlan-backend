package com.erp.erp_backend.auth.controller;

import com.erp.erp_backend.auth.dto.LoginRequest;
import com.erp.erp_backend.auth.dto.LoginResponse;
import com.erp.erp_backend.auth.dto.RefreshTokenRequest;
import com.erp.erp_backend.auth.dto.RegisterRequest;
import com.erp.erp_backend.auth.service.AuthService;
import com.erp.erp_backend.common.util.ApiResponse;
import com.erp.erp_backend.security.CustomUserDetails;
import com.erp.erp_backend.user.dto.UserResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /** Every role (MD / MANAGER / EMPLOYEE) logs in through this single endpoint. */
    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.success("Login successful", authService.login(request));
    }

    /**
     * Creates a new account below the caller in the hierarchy:
     * MD -> creates MANAGER, MANAGER -> creates EMPLOYEE.
     * There is no public self-signup, matching a real ERP onboarding flow.
     */
    @PostMapping("/register")
    @PreAuthorize("hasAnyRole('MD', 'MANAGER')")
    public ResponseEntity<ApiResponse<UserResponse>> register(@AuthenticationPrincipal CustomUserDetails currentUser,
                                                                @Valid @RequestBody RegisterRequest request) {
        UserResponse created = authService.register(request, currentUser.getId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("User created", created));
    }

    @PostMapping("/refresh")
    public ApiResponse<LoginResponse> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return ApiResponse.success(authService.refreshToken(request));
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout(@AuthenticationPrincipal CustomUserDetails currentUser) {
        authService.logout(currentUser.getId());
        return ApiResponse.success("Logged out", null);
    }
}
