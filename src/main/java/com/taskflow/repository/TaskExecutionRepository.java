package com.taskflow.repository;

import com.taskflow.model.TaskExecution;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TaskExecutionRepository extends JpaRepository<TaskExecution, Long> {

    List<TaskExecution> findByWorkflowExecutionIdOrderByIdAsc(Long workflowExecutionId);
}
