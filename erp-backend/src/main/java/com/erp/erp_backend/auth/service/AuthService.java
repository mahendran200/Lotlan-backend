
package com.erp.erp_backend.auth.service;

import com.erp.erp_backend.auth.dto.LoginRequest;
import com.erp.erp_backend.auth.dto.LoginResponse;
import com.erp.erp_backend.auth.dto.RefreshTokenRequest;
import com.erp.erp_backend.auth.dto.RegisterRequest;

public interface AuthService {

    LoginResponse login(LoginRequest request);

    String register(RegisterRequest request);

    LoginResponse refreshToken(RefreshTokenRequest request);

}
