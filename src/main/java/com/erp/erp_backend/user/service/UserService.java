package com.erp.erp_backend.user.service;

import com.erp.erp_backend.common.enums.RoleType;
import com.erp.erp_backend.user.dto.UserResponse;
import com.erp.erp_backend.user.dto.UserUpdateRequest;

import java.util.List;

public interface UserService {
    UserResponse getById(Long id);
    UserResponse getByEmail(String email);
    List<UserResponse> getAll();
    List<UserResponse> getByRole(RoleType role);
    List<UserResponse> getEmployeesOfManager(Long managerId);
    UserResponse update(Long id, UserUpdateRequest request);
    void deactivate(Long id);
    void delete(Long id);
}
