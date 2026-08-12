package com.erp.erp_backend.task.service;

import com.erp.erp_backend.task.dto.TaskRequest;
import com.erp.erp_backend.task.dto.TaskResponse;

import java.util.List;

public interface TaskService {

    /** Manager (or MD) assigns a new task to one of their employees. */
    TaskResponse assignTask(Long managerId, TaskRequest request);

    TaskResponse getById(Long id);

    /** Tasks assigned TO the given employee. */
    List<TaskResponse> getMyTasks(Long employeeId);

    /** Tasks assigned BY the given manager. */
    List<TaskResponse> getTasksAssignedByMe(Long managerId);

    /** Employee moves task to IN_PROGRESS. */
    TaskResponse startTask(Long taskId, Long employeeId);

    /** Employee submits completed work. */
    TaskResponse submitTask(Long taskId, Long employeeId, String remarks);

    /** Manager approves a submitted task -> COMPLETED. */
    TaskResponse approveTask(Long taskId, Long managerId, String remarks);

    /** Manager rejects a submitted task -> sends back to IN_PROGRESS. */
    TaskResponse rejectTask(Long taskId, Long managerId, String remarks);

    void deleteTask(Long taskId, Long requesterId);
}
