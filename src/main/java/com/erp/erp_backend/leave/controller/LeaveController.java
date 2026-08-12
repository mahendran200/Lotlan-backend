package com.erp.erp_backend.leave.controller;

import com.erp.erp_backend.common.util.ApiResponse;
import com.erp.erp_backend.leave.dto.LeaveRequestDto;
import com.erp.erp_backend.leave.dto.LeaveResponse;
import com.erp.erp_backend.leave.service.LeaveService;
import com.erp.erp_backend.security.CustomUserDetails;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/leaves")
public class LeaveController {

    private final LeaveService leaveService;

    public LeaveController(LeaveService leaveService) {
        this.leaveService = leaveService;
    }

    @PostMapping
    public ApiResponse<LeaveResponse> apply(@AuthenticationPrincipal CustomUserDetails currentUser,
                                             @Valid @RequestBody LeaveRequestDto request) {
        return ApiResponse.success("Leave requested", leaveService.apply(currentUser.getId(), request));
    }

    @GetMapping("/my")
    public ApiResponse<List<LeaveResponse>> myLeaves(@AuthenticationPrincipal CustomUserDetails currentUser) {
        return ApiResponse.success(leaveService.getMyLeaves(currentUser.getId()));
    }

    @GetMapping("/pending-approvals")
    @PreAuthorize("hasAnyRole('MANAGER', 'MD')")
    public ApiResponse<List<LeaveResponse>> pendingApprovals(@AuthenticationPrincipal CustomUserDetails currentUser) {
        return ApiResponse.success(leaveService.getPendingApprovals(currentUser.getId()));
    }

    @PatchMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('MANAGER', 'MD')")
    public ApiResponse<LeaveResponse> approve(@AuthenticationPrincipal CustomUserDetails currentUser, @PathVariable Long id) {
        return ApiResponse.success("Leave approved", leaveService.approve(id, currentUser.getId()));
    }

    @PatchMapping("/{id}/reject")
    @PreAuthorize("hasAnyRole('MANAGER', 'MD')")
    public ApiResponse<LeaveResponse> reject(@AuthenticationPrincipal CustomUserDetails currentUser, @PathVariable Long id) {
        return ApiResponse.success("Leave rejected", leaveService.reject(id, currentUser.getId()));
    }
}
