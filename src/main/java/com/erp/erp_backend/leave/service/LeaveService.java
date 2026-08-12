package com.erp.erp_backend.leave.service;

import com.erp.erp_backend.leave.dto.LeaveRequestDto;
import com.erp.erp_backend.leave.dto.LeaveResponse;

import java.util.List;

public interface LeaveService {
    LeaveResponse apply(Long userId, LeaveRequestDto request);
    List<LeaveResponse> getMyLeaves(Long userId);
    /** Pending requests waiting on this user (manager or MD) to review. */
    List<LeaveResponse> getPendingApprovals(Long approverId);
    LeaveResponse approve(Long leaveId, Long reviewerId);
    LeaveResponse reject(Long leaveId, Long reviewerId);
}
