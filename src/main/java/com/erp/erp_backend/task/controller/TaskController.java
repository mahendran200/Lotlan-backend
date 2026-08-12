package com.erp.erp_backend.task.controller;

import com.erp.erp_backend.common.util.ApiResponse;
import com.erp.erp_backend.security.CustomUserDetails;
import com.erp.erp_backend.task.dto.TaskRequest;
import com.erp.erp_backend.task.dto.TaskResponse;
import com.erp.erp_backend.task.dto.TaskStatusUpdateRequest;
import com.erp.erp_backend.task.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    /** Manager (or MD) assigns a task to an employee on their team. */
    @PostMapping
    @PreAuthorize("hasAnyRole('MANAGER', 'MD')")
    public ResponseEntity<ApiResponse<TaskResponse>> assign(@AuthenticationPrincipal CustomUserDetails currentUser,
                                                              @Valid @RequestBody TaskRequest request) {
        TaskResponse created = taskService.assignTask(currentUser.getId(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Task assigned", created));
    }

    /** Employee: tasks assigned to me. */
    @GetMapping("/my")
    public ApiResponse<List<TaskResponse>> myTasks(@AuthenticationPrincipal CustomUserDetails currentUser) {
        return ApiResponse.success(taskService.getMyTasks(currentUser.getId()));
    }

    /** Manager: tasks I've assigned to my team. */
    @GetMapping("/assigned-by-me")
    @PreAuthorize("hasAnyRole('MANAGER', 'MD')")
    public ApiResponse<List<TaskResponse>> assignedByMe(@AuthenticationPrincipal CustomUserDetails currentUser) {
        return ApiResponse.success(taskService.getTasksAssignedByMe(currentUser.getId()));
    }

    @GetMapping("/{id}")
    public ApiResponse<TaskResponse> getById(@PathVariable Long id) {
        return ApiResponse.success(taskService.getById(id));
    }

    /** Employee moves a task from ASSIGNED to IN_PROGRESS. */
    @PatchMapping("/{id}/start")
    public ApiResponse<TaskResponse> start(@AuthenticationPrincipal CustomUserDetails currentUser, @PathVariable Long id) {
        return ApiResponse.success("Task started", taskService.startTask(id, currentUser.getId()));
    }

    /** Employee submits completed work for review. */
    @PostMapping("/{id}/submit")
    public ApiResponse<TaskResponse> submit(@AuthenticationPrincipal CustomUserDetails currentUser,
                                             @PathVariable Long id,
                                             @RequestBody(required = false) TaskStatusUpdateRequest body) {
        String remarks = body != null ? body.getRemarks() : null;
        return ApiResponse.success("Task submitted", taskService.submitTask(id, currentUser.getId(), remarks));
    }

    /** Manager approves a submitted task. */
    @PostMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('MANAGER', 'MD')")
    public ApiResponse<TaskResponse> approve(@AuthenticationPrincipal CustomUserDetails currentUser,
                                              @PathVariable Long id,
                                              @RequestBody(required = false) TaskStatusUpdateRequest body) {
        String remarks = body != null ? body.getRemarks() : null;
        return ApiResponse.success("Task approved", taskService.approveTask(id, currentUser.getId(), remarks));
    }

    /** Manager rejects a submitted task, sending it back to the employee. */
    @PostMapping("/{id}/reject")
    @PreAuthorize("hasAnyRole('MANAGER', 'MD')")
    public ApiResponse<TaskResponse> reject(@AuthenticationPrincipal CustomUserDetails currentUser,
                                             @PathVariable Long id,
                                             @RequestBody(required = false) TaskStatusUpdateRequest body) {
        String remarks = body != null ? body.getRemarks() : null;
        return ApiResponse.success("Task sent back to employee", taskService.rejectTask(id, currentUser.getId(), remarks));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('MANAGER', 'MD')")
    public ApiResponse<Void> delete(@AuthenticationPrincipal CustomUserDetails currentUser, @PathVariable Long id) {
        taskService.deleteTask(id, currentUser.getId());
        return ApiResponse.success("Task deleted", null);
    }
}
