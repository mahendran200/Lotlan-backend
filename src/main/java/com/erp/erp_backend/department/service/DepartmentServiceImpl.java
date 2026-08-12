package com.erp.erp_backend.department.service;

import com.erp.erp_backend.common.exception.DuplicateResourceException;
import com.erp.erp_backend.common.exception.ResourceNotFoundException;
import com.erp.erp_backend.department.dto.DepartmentRequest;
import com.erp.erp_backend.department.dto.DepartmentResponse;
import com.erp.erp_backend.department.entity.Department;
import com.erp.erp_backend.department.repository.DepartmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class DepartmentServiceImpl implements DepartmentService {

    private final DepartmentRepository departmentRepository;

    public DepartmentServiceImpl(DepartmentRepository departmentRepository) {
        this.departmentRepository = departmentRepository;
    }

    @Override
    @Transactional
    public DepartmentResponse create(DepartmentRequest request) {
        if (departmentRepository.existsByName(request.getName())) {
            throw new DuplicateResourceException("Department '" + request.getName() + "' already exists");
        }
        Department department = Department.builder()
                .name(request.getName())
                .type(request.getType())
                .description(request.getDescription())
                .build();
        return toResponse(departmentRepository.save(department));
    }

    @Override
    public DepartmentResponse getById(Long id) {
        return toResponse(findDepartment(id));
    }

    @Override
    public List<DepartmentResponse> getAll() {
        return departmentRepository.findAll().stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public DepartmentResponse update(Long id, DepartmentRequest request) {
        Department department = findDepartment(id);
        department.setName(request.getName());
        department.setType(request.getType());
        department.setDescription(request.getDescription());
        return toResponse(departmentRepository.save(department));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        departmentRepository.delete(findDepartment(id));
    }

    private Department findDepartment(Long id) {
        return departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department", "id", id));
    }

    private DepartmentResponse toResponse(Department d) {
        return DepartmentResponse.builder()
                .id(d.getId())
                .name(d.getName())
                .type(d.getType())
                .description(d.getDescription())
                .build();
    }
}
