package com.erp.erp_backend.task.service;

import com.erp.erp_backend.task.dto.TaskRequest;
import com.erp.erp_backend.task.dto.TaskResponse;
import com.erp.erp_backend.task.dto.TaskStatusUpdateRequest;
import com.erp.erp_backend.task.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;

    @Override
    public TaskResponse createTask(TaskRequest request) {
        return new TaskResponse();
    }

    @Override
    public TaskResponse getTaskById(Long id) {
        return new TaskResponse();
    }

    @Override
    public List<TaskResponse> getAllTasks() {
        return List.of();
    }

    @Override
    public TaskResponse updateTask(Long id, TaskRequest request) {
        return new TaskResponse();
    }

    @Override
    public TaskResponse updateTaskStatus(Long id, TaskStatusUpdateRequest request) {
        return new TaskResponse();
    }

    @Override
    public void deleteTask(Long id) {

    }

}