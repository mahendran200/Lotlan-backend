package com.erp.erp_backend.task.dto;

import com.erp.erp_backend.common.enums.Priority;
import com.erp.erp_backend.common.enums.TaskStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TaskResponse {
    private Long id;
    private String title;
    private String description;

    private Long assignedByUserId;
    private String assignedByName;

    private Long assignedToUserId;
    private String assignedToName;

    private Priority priority;
    private TaskStatus status;

    private LocalDate dueDate;
    private boolean overdue;

    private String submissionRemarks;
    private String reviewRemarks;

    private LocalDateTime submittedAt;
    private LocalDateTime reviewedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
