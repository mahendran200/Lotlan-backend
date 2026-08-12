package com.erp.erp_backend.user.controller;

import com.erp.erp_backend.common.enums.RoleType;
import com.erp.erp_backend.common.util.ApiResponse;
import com.erp.erp_backend.security.CustomUserDetails;
import com.erp.erp_backend.user.dto.UserResponse;
import com.erp.erp_backend.user.dto.UserUpdateRequest;
import com.erp.erp_backend.user.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    public ApiResponse<UserResponse> me(@AuthenticationPrincipal CustomUserDetails currentUser) {
        return ApiResponse.success(userService.getById(currentUser.getId()));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('MD', 'MANAGER')")
    public ApiResponse<List<UserResponse>> getAll() {
        return ApiResponse.success(userService.getAll());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('MD', 'MANAGER')")
    public ApiResponse<UserResponse> getById(@PathVariable Long id) {
        return ApiResponse.success(userService.getById(id));
    }

    /** MD viewing all managers in the org. */
    @GetMapping("/managers")
    @PreAuthorize("hasRole('MD')")
    public ApiResponse<List<UserResponse>> getManagers() {
        return ApiResponse.success(userService.getByRole(RoleType.MANAGER));
    }

    /** Manager viewing their own team of employees. */
    @GetMapping("/my-team")
    @PreAuthorize("hasAnyRole('MANAGER', 'MD')")
    public ApiResponse<List<UserResponse>> myTeam(@AuthenticationPrincipal CustomUserDetails currentUser) {
        return ApiResponse.success(userService.getEmployeesOfManager(currentUser.getId()));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('MD', 'MANAGER')")
    public ApiResponse<UserResponse> update(@PathVariable Long id, @Valid @RequestBody UserUpdateRequest request) {
        return ApiResponse.success("User updated", userService.update(id, request));
    }

    @PatchMapping("/{id}/deactivate")
    @PreAuthorize("hasAnyRole('MD', 'MANAGER')")
    public ApiResponse<Void> deactivate(@PathVariable Long id) {
        userService.deactivate(id);
        return ApiResponse.success("User deactivated", null);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('MD')")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        userService.delete(id);
        return ApiResponse.success("User deleted", null);
    }
}
