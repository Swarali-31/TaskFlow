package com.taskflow.repository;

import com.taskflow.model.WorkflowExecution;
import com.taskflow.model.enums.ExecutionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface WorkflowExecutionRepository extends JpaRepository<WorkflowExecution, Long> {

    List<WorkflowExecution> findByWorkflowId(Long workflowId);

    List<WorkflowExecution> findByEventId(Long eventId);

    List<WorkflowExecution> findByStatus(ExecutionStatus status);

    @Query("SELECT e FROM WorkflowExecution e JOIN FETCH e.workflow WHERE e.event.triggeredBy = :username ORDER BY e.startedAt DESC")
    List<WorkflowExecution> findByEventTriggeredByOrderByStartedAtDesc(String username);

    @Query("SELECT e FROM WorkflowExecution e JOIN FETCH e.workflow JOIN FETCH e.taskExecutions WHERE e.id = :id")
    java.util.Optional<WorkflowExecution> findByIdWithDetails(Long id);
}
