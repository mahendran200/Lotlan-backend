package com.erp.erp_backend.dashboard.controller;

import com.erp.erp_backend.common.util.ApiResponse;
import com.erp.erp_backend.dashboard.dto.DashboardResponse;
import com.erp.erp_backend.dashboard.service.DashboardService;
import com.erp.erp_backend.security.CustomUserDetails;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping
    public ApiResponse<DashboardResponse> getDashboard(@AuthenticationPrincipal CustomUserDetails currentUser) {
        return ApiResponse.success(dashboardService.getDashboard(currentUser));
    }
}
