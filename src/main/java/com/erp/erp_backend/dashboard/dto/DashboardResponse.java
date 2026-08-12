package com.erp.erp_backend.dashboard.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardResponse {
    // Populated differently depending on the caller's role
    private long totalUsers;
    private long totalManagers;
    private long totalEmployees;
    private long totalDepartments;

    private long totalTasksAssigned;
    private long tasksInProgress;
    private long tasksSubmitted;
    private long tasksCompleted;
    private long tasksOverdue;
}
