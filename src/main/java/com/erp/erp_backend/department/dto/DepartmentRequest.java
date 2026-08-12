package com.erp.erp_backend.department.dto;

import com.erp.erp_backend.common.enums.DepartmentType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class DepartmentRequest {

    @NotBlank
    private String name;

    @NotNull
    private DepartmentType type;

    private String description;
}
