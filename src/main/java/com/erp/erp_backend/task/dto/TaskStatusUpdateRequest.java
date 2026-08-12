package com.erp.erp_backend.task.dto;

import com.erp.erp_backend.common.enums.TaskStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class TaskStatusUpdateRequest {

    @NotNull
    private TaskStatus status;

    /** Optional note - e.g. submission remarks or a review comment. */
    private String remarks;
}
