package com.erp.erp_backend.task.dto;

import com.erp.erp_backend.common.enums.Priority;
import com.erp.erp_backend.common.enums.TaskStatus;
import lombok.Data;

import java.time.LocalDate;

@Data
public class TaskResponse {

    private Long id;

    private String title;

    private String description;

    private Priority priority;

    private TaskStatus status;

    private LocalDate dueDate;

    private String assignedBy;

    private String assignedTo;

}
