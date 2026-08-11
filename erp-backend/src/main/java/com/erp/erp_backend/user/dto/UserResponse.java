
package com.erp.erp_backend.user.dto;

import com.erp.erp_backend.common.enums.RoleType;
import lombok.Data;

@Data
public class UserResponse {

    private Long id;

    private String firstName;

    private String lastName;

    private String email;

    private String phoneNumber;

    private RoleType role;

    private Boolean active;

}
