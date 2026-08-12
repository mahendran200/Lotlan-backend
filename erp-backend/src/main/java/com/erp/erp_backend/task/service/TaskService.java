package com.erp.erp_backend.task.service;

import com.erp.erp_backend.task.dto.TaskRequest;
import com.erp.erp_backend.task.dto.TaskResponse;
import com.erp.erp_backend.task.dto.TaskStatusUpdateRequest;

import java.util.List;

public interface TaskService {

    TaskResponse createTask(TaskRequest request);

    TaskResponse getTaskById(Long id);

    List<TaskResponse> getAllTasks();

    TaskResponse updateTask(Long id, TaskRequest request);

    TaskResponse updateTaskStatus(Long id, TaskStatusUpdateRequest request);

    void deleteTask(Long id);

}
