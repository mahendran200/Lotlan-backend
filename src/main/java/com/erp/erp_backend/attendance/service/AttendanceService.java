package com.erp.erp_backend.attendance.service;

import com.erp.erp_backend.attendance.dto.AttendanceResponse;

import java.util.List;

public interface AttendanceService {
    AttendanceResponse checkIn(Long userId);
    AttendanceResponse checkOut(Long userId);
    List<AttendanceResponse> getMyAttendance(Long userId);
}
