package com.erp.erp_backend.attendance.controller;

import com.erp.erp_backend.attendance.dto.AttendanceResponse;
import com.erp.erp_backend.attendance.service.AttendanceService;
import com.erp.erp_backend.common.util.ApiResponse;
import com.erp.erp_backend.security.CustomUserDetails;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/attendance")
public class AttendanceController {

    private final AttendanceService attendanceService;

    public AttendanceController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    @PostMapping("/check-in")
    public ApiResponse<AttendanceResponse> checkIn(@AuthenticationPrincipal CustomUserDetails currentUser) {
        return ApiResponse.success("Checked in", attendanceService.checkIn(currentUser.getId()));
    }

    @PostMapping("/check-out")
    public ApiResponse<AttendanceResponse> checkOut(@AuthenticationPrincipal CustomUserDetails currentUser) {
        return ApiResponse.success("Checked out", attendanceService.checkOut(currentUser.getId()));
    }

    @GetMapping("/my")
    public ApiResponse<List<AttendanceResponse>> myAttendance(@AuthenticationPrincipal CustomUserDetails currentUser) {
        return ApiResponse.success(attendanceService.getMyAttendance(currentUser.getId()));
    }
}
