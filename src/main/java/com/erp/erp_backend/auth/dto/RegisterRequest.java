package com.erp.erp_backend.auth.dto;

import com.erp.erp_backend.common.enums.RoleType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * Used by MD to create Manager accounts, and by Manager to create Employee accounts.
 * Public self-registration is NOT exposed — see AuthController for who can call this.
 */
@Data
public class RegisterRequest {

    @NotBlank
    private String fullName;

    @NotBlank
    @Email
    private String email;

    @NotBlank
    @Size(min = 6, message = "Password must be at least 6 characters")
    private String password;

    @NotNull
    private RoleType role;

    private Long departmentId;

    /** Required when role == EMPLOYEE: which manager they report to. */
    private Long managerId;

    private String phoneNumber;
}
