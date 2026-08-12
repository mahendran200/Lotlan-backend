package com.erp.erp_backend.department.service;

import com.erp.erp_backend.department.dto.DepartmentRequest;
import com.erp.erp_backend.department.dto.DepartmentResponse;

import java.util.List;

public interface DepartmentService {
    DepartmentResponse create(DepartmentRequest request);
    DepartmentResponse getById(Long id);
    List<DepartmentResponse> getAll();
    DepartmentResponse update(Long id, DepartmentRequest request);
    void delete(Long id);
}
