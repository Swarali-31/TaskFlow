package com.taskflow.repository;

import com.taskflow.model.WorkflowTask;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WorkflowTaskRepository extends JpaRepository<WorkflowTask, Long> {

    List<WorkflowTask> findByWorkflowIdOrderByStepOrderAsc(Long workflowId);
}
