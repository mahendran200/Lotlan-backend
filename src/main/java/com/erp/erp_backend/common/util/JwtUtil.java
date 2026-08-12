package com.erp.erp_backend.common.util;

import com.erp.erp_backend.common.constants.AppConstants;
import org.springframework.stereotype.Component;

/**
 * Small helper for pulling a raw JWT out of the Authorization header.
 * Token generation/validation lives in security.JwtTokenProvider.
 */
@Component
public class JwtUtil {

    public String resolveToken(String authHeader) {
        if (authHeader != null && authHeader.startsWith(AppConstants.BEARER_PREFIX)) {
            return authHeader.substring(AppConstants.BEARER_PREFIX.length());
        }
        return null;
    }
}
