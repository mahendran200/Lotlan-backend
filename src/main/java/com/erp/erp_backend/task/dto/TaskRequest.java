package com.erp.erp_backend.task.dto;

import com.erp.erp_backend.common.enums.Priority;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

/** Submitted by a MANAGER (or MD) to assign a task to one of their employees. */
@Data
public class TaskRequest {

    @NotBlank
    private String title;

    private String description;

    @NotNull
    private Long assignedToUserId;

    private Priority priority;

    @Future(message = "Due date must be in the future")
    private LocalDate dueDate;
}
