package com.erp.erp_backend.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoginResponse {
    private Long userId;
    private String fullName;
    private String email;
    private String role;
    private String accessToken;
    private String refreshToken;
    private String tokenType;
}
