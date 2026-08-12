package com.erp.erp_backend.user.dto;

import com.erp.erp_backend.common.enums.RoleType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponse {
    private Long id;
    private String fullName;
    private String email;
    private RoleType role;
    private Long departmentId;
    private String departmentName;
    private Long managerId;
    private String managerName;
    private String phoneNumber;
    private boolean active;
}
