package com.erp.erp_backend.user.service;

import com.erp.erp_backend.user.dto.UserRequest;
import com.erp.erp_backend.user.dto.UserResponse;
import com.erp.erp_backend.user.dto.UserUpdateRequest;

import java.util.List;

public interface UserService {

    UserResponse createUser(UserRequest userRequest);

    UserResponse getUserById(Long id);

    List<UserResponse> getAllUsers();

    UserResponse updateUser(Long id, UserUpdateRequest userUpdateRequest);

    void deleteUser(Long id);

}