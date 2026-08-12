package com.erp.erp_backend.dashboard.service;

import com.erp.erp_backend.dashboard.dto.DashboardResponse;
import com.erp.erp_backend.security.CustomUserDetails;

public interface DashboardService {
    /** Returns different aggregates depending on whether the caller is MD, MANAGER, or EMPLOYEE. */
    DashboardResponse getDashboard(CustomUserDetails currentUser);
}
