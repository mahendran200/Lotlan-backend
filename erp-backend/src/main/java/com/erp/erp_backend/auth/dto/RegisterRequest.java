package com.erp.erp_backend.auth.dto;

import com.erp.erp_backend.common.enums.RoleType;
import lombok.Data;

@Data
public class RegisterRequest {

    private String firstName;

    private String lastName;

    private String email;

    private String password;

    private String phoneNumber;

    private RoleType role;

}
