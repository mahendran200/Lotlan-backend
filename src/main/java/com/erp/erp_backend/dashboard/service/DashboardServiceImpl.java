package com.erp.erp_backend.dashboard.service;

import com.erp.erp_backend.common.enums.RoleType;
import com.erp.erp_backend.common.enums.TaskStatus;
import com.erp.erp_backend.dashboard.dto.DashboardResponse;
import com.erp.erp_backend.department.repository.DepartmentRepository;
import com.erp.erp_backend.security.CustomUserDetails;
import com.erp.erp_backend.task.entity.Task;
import com.erp.erp_backend.task.repository.TaskRepository;
import com.erp.erp_backend.user.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DashboardServiceImpl implements DashboardService {

    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final TaskRepository taskRepository;

    public DashboardServiceImpl(UserRepository userRepository,
                                 DepartmentRepository departmentRepository,
                                 TaskRepository taskRepository) {
        this.userRepository = userRepository;
        this.departmentRepository = departmentRepository;
        this.taskRepository = taskRepository;
    }

    @Override
    public DashboardResponse getDashboard(CustomUserDetails currentUser) {
        RoleType role = currentUser.getUser().getRole();

        DashboardResponse.DashboardResponseBuilder builder = DashboardResponse.builder();

        if (role == RoleType.MD) {
            builder.totalUsers(userRepository.count())
                   .totalManagers(userRepository.findByRole(RoleType.MANAGER).size())
                   .totalEmployees(userRepository.findByRole(RoleType.EMPLOYEE).size())
                   .totalDepartments(departmentRepository.count());
        }

        List<Task> relevantTasks = switch (role) {
            case MD -> taskRepository.findAll();
            case MANAGER -> taskRepository.findByAssignedById(currentUser.getId());
            case EMPLOYEE -> taskRepository.findByAssignedToId(currentUser.getId());
        };

        builder.totalTasksAssigned(relevantTasks.size())
               .tasksInProgress(count(relevantTasks, TaskStatus.IN_PROGRESS))
               .tasksSubmitted(count(relevantTasks, TaskStatus.SUBMITTED))
               .tasksCompleted(count(relevantTasks, TaskStatus.COMPLETED))
               .tasksOverdue(relevantTasks.stream()
                       .filter(t -> t.getStatus() != TaskStatus.COMPLETED
                               && t.getDueDate() != null
                               && t.getDueDate().isBefore(java.time.LocalDate.now()))
                       .count());

        return builder.build();
    }

    private long count(List<Task> tasks, TaskStatus status) {
        return tasks.stream().filter(t -> t.getStatus() == status).count();
    }
}
