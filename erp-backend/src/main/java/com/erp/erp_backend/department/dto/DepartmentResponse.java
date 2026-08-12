package com.erp.erp_backend.department.dto;

import lombok.Data;

@Data
public class DepartmentResponse {

    private Long id;

    private String departmentName;

    private String description;

    private Boolean active;

}
