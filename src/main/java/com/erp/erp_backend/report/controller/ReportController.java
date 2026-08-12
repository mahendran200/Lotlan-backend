package com.erp.erp_backend.report.controller;

import com.erp.erp_backend.common.enums.RoleType;
import com.erp.erp_backend.common.util.ApiResponse;
import com.erp.erp_backend.report.dto.TaskReportRow;
import com.erp.erp_backend.report.service.ReportService;
import com.erp.erp_backend.security.CustomUserDetails;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/reports")
@PreAuthorize("hasAnyRole('MANAGER', 'MD')")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/tasks")
    public ApiResponse<List<TaskReportRow>> taskReport(@AuthenticationPrincipal CustomUserDetails currentUser) {
        boolean isMD = currentUser.getUser().getRole() == RoleType.MD;
        return ApiResponse.success(reportService.getTaskReport(currentUser.getId(), isMD));
    }
}
