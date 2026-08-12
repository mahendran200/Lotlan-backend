package com.erp.erp_backend.report.dto;

import com.erp.erp_backend.common.enums.Priority;
import com.erp.erp_backend.common.enums.TaskStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TaskReportRow {
    private Long taskId;
    private String title;
    private String assignedTo;
    private String assignedBy;
    private TaskStatus status;
    private Priority priority;
    private LocalDate dueDate;
}
