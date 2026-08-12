package com.erp.erp_backend.user.dto;

import com.erp.erp_backend.common.enums.RoleType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UserRequest {

    @NotBlank
    private String fullName;

    @NotBlank
    @Email
    private String email;

    @NotNull
    private RoleType role;

    private Long departmentId;
    private Long managerId;
    private String phoneNumber;
}
