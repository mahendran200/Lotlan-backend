package com.erp.erp_backend.task.repository;

import com.erp.erp_backend.common.enums.TaskStatus;
import com.erp.erp_backend.task.entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findByAssignedToId(Long employeeId);

    List<Task> findByAssignedToIdAndStatus(Long employeeId, TaskStatus status);

    List<Task> findByAssignedById(Long managerId);

    List<Task> findByAssignedByIdAndStatus(Long managerId, TaskStatus status);
}
