package com.erp.erp_backend.report.service;

import com.erp.erp_backend.report.dto.TaskReportRow;
import com.erp.erp_backend.task.entity.Task;
import com.erp.erp_backend.task.repository.TaskRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReportServiceImpl implements ReportService {

    private final TaskRepository taskRepository;

    public ReportServiceImpl(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Override
    public List<TaskReportRow> getTaskReport(Long requesterId, boolean isMD) {
        List<Task> tasks = isMD ? taskRepository.findAll() : taskRepository.findByAssignedById(requesterId);
        return tasks.stream().map(this::toRow).collect(Collectors.toList());
    }

    private TaskReportRow toRow(Task t) {
        return TaskReportRow.builder()
                .taskId(t.getId())
                .title(t.getTitle())
                .assignedTo(t.getAssignedTo().getFullName())
                .assignedBy(t.getAssignedBy().getFullName())
                .status(t.getStatus())
                .priority(t.getPriority())
                .dueDate(t.getDueDate())
                .build();
    }
}
