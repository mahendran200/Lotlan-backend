package com.erp.erp_backend.user.dto;

import com.erp.erp_backend.common.enums.RoleType;
import lombok.Data;

@Data
public class UserRequest {

    private String firstName;

    private String lastName;

    private String email;

    private String password;

    private String phoneNumber;

    private RoleType role;

}
