package com.erp.erp_backend.task.dto;

import com.erp.erp_backend.common.enums.TaskStatus;
import lombok.Data;

@Data
public class TaskStatusUpdateRequest {

    private TaskStatus status;

}