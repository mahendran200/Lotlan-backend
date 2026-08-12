package com.erp.erp_backend.task.repository;

import com.erp.erp_backend.task.entity.TaskComment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskCommentRepository extends JpaRepository<TaskComment, Long> {

}
