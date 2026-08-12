package com.erp.erp_backend.leave.repository;

import com.erp.erp_backend.leave.entity.LeaveRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, Long> {
    List<LeaveRequest> findByUserId(Long userId);

    /** Requests waiting on a specific approver (manager or MD) to act. */
    List<LeaveRequest> findByApproverIdAndStatusOrderByCreatedAtDesc(
            Long approverId, com.erp.erp_backend.common.enums.LeaveStatus status);
}
