package com.erp.erp_backend.task.dto;

import com.erp.erp_backend.common.enums.Priority;
import lombok.Data;

import java.time.LocalDate;

@Data
public class TaskRequest {

    private String title;

    private String description;

    private Priority priority;

    private LocalDate dueDate;

    private Long assignedBy;

    private Long assignedTo;

}