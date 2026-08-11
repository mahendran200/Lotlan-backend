package com.erp.erp_backend.user.service;

import com.erp.erp_backend.common.exception.ResourceNotFoundException;
import com.erp.erp_backend.user.dto.UserRequest;
import com.erp.erp_backend.user.dto.UserResponse;
import com.erp.erp_backend.user.dto.UserUpdateRequest;
import com.erp.erp_backend.user.entity.User;
import com.erp.erp_backend.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Override
    public UserResponse createUser(UserRequest request) {
        return new UserResponse();
    }

    @Override
    public UserResponse getUserById(Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        return new UserResponse();
    }

    @Override
    public List<UserResponse> getAllUsers() {
        return List.of();
    }

    @Override
    public UserResponse updateUser(Long id, UserUpdateRequest request) {
        return new UserResponse();
    }

    @Override
    public void deleteUser(Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        userRepository.delete(user);
    }

}