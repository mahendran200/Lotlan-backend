package com.erp.erp_backend.task.service;

import com.erp.erp_backend.common.enums.NotificationType;
import com.erp.erp_backend.common.enums.TaskStatus;
import com.erp.erp_backend.common.exception.BadRequestException;
import com.erp.erp_backend.common.exception.ResourceNotFoundException;
import com.erp.erp_backend.common.exception.UnauthorizedException;
import com.erp.erp_backend.common.util.DateUtil;
import com.erp.erp_backend.notification.service.NotificationService;
import com.erp.erp_backend.task.dto.TaskRequest;
import com.erp.erp_backend.task.dto.TaskResponse;
import com.erp.erp_backend.task.entity.Task;
import com.erp.erp_backend.task.repository.TaskRepository;
import com.erp.erp_backend.user.entity.User;
import com.erp.erp_backend.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public TaskServiceImpl(TaskRepository taskRepository,
                            UserRepository userRepository,
                            NotificationService notificationService) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    @Override
    @Transactional
    public TaskResponse assignTask(Long managerId, TaskRequest request) {
        User manager = userRepository.findById(managerId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", managerId));

        User employee = userRepository.findById(request.getAssignedToUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Employee", "id", request.getAssignedToUserId()));

        // A manager may only assign tasks to employees who report to them.
        // The MD may assign to anyone.
        boolean managerIsMD = manager.getRole().name().equals("MD");
        boolean employeeReportsToManager = employee.getManager() != null
                && employee.getManager().getId().equals(manager.getId());

        if (!managerIsMD && !employeeReportsToManager) {
            throw new BadRequestException("You can only assign tasks to employees on your own team");
        }

        Task task = Task.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .assignedBy(manager)
                .assignedTo(employee)
                .priority(request.getPriority() != null ? request.getPriority() : com.erp.erp_backend.common.enums.Priority.MEDIUM)
                .status(TaskStatus.ASSIGNED)
                .dueDate(request.getDueDate())
                .build();

        Task saved = taskRepository.save(task);

        notificationService.notify(
                employee,
                "New task assigned: " + saved.getTitle(),
                manager.getFullName() + " assigned you a new task" +
                        (saved.getDueDate() != null ? " due " + DateUtil.formatDate(saved.getDueDate()) : ""),
                NotificationType.TASK_ASSIGNED,
                saved.getId()
        );

        return toResponse(saved);
    }

    @Override
    public TaskResponse getById(Long id) {
        return toResponse(findTask(id));
    }

    @Override
    public List<TaskResponse> getMyTasks(Long employeeId) {
        return taskRepository.findByAssignedToId(employeeId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<TaskResponse> getTasksAssignedByMe(Long managerId) {
        return taskRepository.findByAssignedById(managerId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public TaskResponse startTask(Long taskId, Long employeeId) {
        Task task = findTask(taskId);
        assertOwnedByEmployee(task, employeeId);

        if (task.getStatus() != TaskStatus.ASSIGNED) {
            throw new BadRequestException("Only an ASSIGNED task can be started");
        }
        task.setStatus(TaskStatus.IN_PROGRESS);
        return toResponse(taskRepository.save(task));
    }

    @Override
    @Transactional
    public TaskResponse submitTask(Long taskId, Long employeeId, String remarks) {
        Task task = findTask(taskId);
        assertOwnedByEmployee(task, employeeId);

        if (task.getStatus() != TaskStatus.IN_PROGRESS && task.getStatus() != TaskStatus.ASSIGNED) {
            throw new BadRequestException("Task cannot be submitted from its current status: " + task.getStatus());
        }

        task.setStatus(TaskStatus.SUBMITTED);
        task.setSubmissionRemarks(remarks);
        task.setSubmittedAt(LocalDateTime.now());
        Task saved = taskRepository.save(task);

        notificationService.notify(
                task.getAssignedBy(),
                "Task submitted: " + task.getTitle(),
                task.getAssignedTo().getFullName() + " submitted their work for review",
                NotificationType.TASK_SUBMITTED,
                task.getId()
        );

        return toResponse(saved);
    }

    @Override
    @Transactional
    public TaskResponse approveTask(Long taskId, Long managerId, String remarks) {
        Task task = findTask(taskId);
        assertOwnedByManager(task, managerId);

        if (task.getStatus() != TaskStatus.SUBMITTED) {
            throw new BadRequestException("Only a SUBMITTED task can be approved");
        }

        task.setStatus(TaskStatus.COMPLETED);
        task.setReviewRemarks(remarks);
        task.setReviewedAt(LocalDateTime.now());
        Task saved = taskRepository.save(task);

        notificationService.notify(
                task.getAssignedTo(),
                "Task approved: " + task.getTitle(),
                "Your submission was approved" + (remarks != null ? ": " + remarks : ""),
                NotificationType.TASK_APPROVED,
                task.getId()
        );

        return toResponse(saved);
    }

    @Override
    @Transactional
    public TaskResponse rejectTask(Long taskId, Long managerId, String remarks) {
        Task task = findTask(taskId);
        assertOwnedByManager(task, managerId);

        if (task.getStatus() != TaskStatus.SUBMITTED) {
            throw new BadRequestException("Only a SUBMITTED task can be rejected");
        }

        task.setStatus(TaskStatus.IN_PROGRESS);
        task.setReviewRemarks(remarks);
        task.setReviewedAt(LocalDateTime.now());
        Task saved = taskRepository.save(task);

        notificationService.notify(
                task.getAssignedTo(),
                "Task sent back: " + task.getTitle(),
                "Your submission needs changes" + (remarks != null ? ": " + remarks : ""),
                NotificationType.TASK_REJECTED,
                task.getId()
        );

        return toResponse(saved);
    }

    @Override
    @Transactional
    public void deleteTask(Long taskId, Long requesterId) {
        Task task = findTask(taskId);
        assertOwnedByManager(task, requesterId);
        taskRepository.delete(task);
    }

    private Task findTask(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task", "id", id));
    }

    private void assertOwnedByEmployee(Task task, Long employeeId) {
        if (!task.getAssignedTo().getId().equals(employeeId)) {
            throw new UnauthorizedException("This task is not assigned to you");
        }
    }

    private void assertOwnedByManager(Task task, Long managerId) {
        if (!task.getAssignedBy().getId().equals(managerId)) {
            throw new UnauthorizedException("You did not assign this task");
        }
    }

    private TaskResponse toResponse(Task t) {
        return TaskResponse.builder()
                .id(t.getId())
                .title(t.getTitle())
                .description(t.getDescription())
                .assignedByUserId(t.getAssignedBy().getId())
                .assignedByName(t.getAssignedBy().getFullName())
                .assignedToUserId(t.getAssignedTo().getId())
                .assignedToName(t.getAssignedTo().getFullName())
                .priority(t.getPriority())
                .status(t.getStatus())
                .dueDate(t.getDueDate())
                .overdue(t.getStatus() != TaskStatus.COMPLETED && DateUtil.isOverdue(t.getDueDate()))
                .submissionRemarks(t.getSubmissionRemarks())
                .reviewRemarks(t.getReviewRemarks())
                .submittedAt(t.getSubmittedAt())
                .reviewedAt(t.getReviewedAt())
                .createdAt(t.getCreatedAt())
                .updatedAt(t.getUpdatedAt())
                .build();
    }
}
