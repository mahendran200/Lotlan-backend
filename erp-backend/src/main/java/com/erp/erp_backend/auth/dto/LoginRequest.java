package com.erp.erp_backend.auth.dto;

import lombok.Data;

@Data
public class LoginRequest {

    private String email;

    private String password;

}
