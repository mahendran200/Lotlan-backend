package com.erp.erp_backend.user.dto;

import lombok.Data;

@Data
public class UserUpdateRequest {
    private String fullName;
    private String phoneNumber;
    private Long departmentId;
    private Long managerId;
    private Boolean active;
}
