package com.erp.erp_backend.report.service;

import com.erp.erp_backend.report.dto.TaskReportRow;

import java.util.List;

public interface ReportService {
    /** Manager: report of their team's tasks. MD: report across all tasks. */
    List<TaskReportRow> getTaskReport(Long requesterId, boolean isMD);
}
