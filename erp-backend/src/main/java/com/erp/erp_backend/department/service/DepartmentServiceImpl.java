package com.erp.erp_backend.department.service;

import com.erp.erp_backend.department.dto.DepartmentRequest;
import com.erp.erp_backend.department.dto.DepartmentResponse;
import com.erp.erp_backend.department.repository.DepartmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DepartmentServiceImpl implements DepartmentService {

    private final DepartmentRepository departmentRepository;

    @Override
    public DepartmentResponse createDepartment(DepartmentRequest request) {
        return new DepartmentResponse();
    }

    @Override
    public DepartmentResponse getDepartmentById(Long id) {
        return new DepartmentResponse();
    }

    @Override
    public List<DepartmentResponse> getAllDepartments() {
        return List.of();
    }

    @Override
    public DepartmentResponse updateDepartment(Long id, DepartmentRequest request) {
        return new DepartmentResponse();
    }

    @Override
    public void deleteDepartment(Long id) {

    }

}
