package com.taskflow.service;

import com.taskflow.dto.ExecutionDetailResponse;
import com.taskflow.dto.ExecutionSummaryResponse;
import com.taskflow.engine.WorkflowEngine;
import com.taskflow.exception.ResourceNotFoundException;
import com.taskflow.model.WorkflowExecution;
import com.taskflow.model.enums.ExecutionStatus;
import com.taskflow.repository.WorkflowExecutionRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ExecutionService {

    private final WorkflowExecutionRepository executionRepository;
    private final WorkflowEngine workflowEngine;

    public ExecutionService(WorkflowExecutionRepository executionRepository,
                            WorkflowEngine workflowEngine) {
        this.executionRepository = executionRepository;
        this.workflowEngine = workflowEngine;
    }

    @Transactional(readOnly = true)
    public List<ExecutionSummaryResponse> getAllExecutions(String username, boolean admin) {
        List<WorkflowExecution> executions = admin
                ? executionRepository.findAll()
                : executionRepository.findByEventTriggeredByOrderByStartedAtDesc(username);
        return executions.stream()
                .map(ExecutionSummaryResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public ExecutionDetailResponse getExecution(Long id, String username, boolean admin) {
        WorkflowExecution execution = executionRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException("Execution not found: " + id));
        assertCanAccess(execution, username, admin);
        return ExecutionDetailResponse.from(execution);
    }

    @Transactional(readOnly = true)
    public List<ExecutionSummaryResponse> getExecutionsByWorkflow(Long workflowId) {
        return executionRepository.findByWorkflowId(workflowId).stream()
                .map(ExecutionSummaryResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ExecutionSummaryResponse> getExecutionsByStatus(ExecutionStatus status) {
        return executionRepository.findByStatus(status).stream()
                .map(ExecutionSummaryResponse::from)
                .toList();
    }

    @Transactional
    public ExecutionDetailResponse retryExecution(Long id) {
        WorkflowExecution execution = workflowEngine.retryExecution(id);
        return ExecutionDetailResponse.from(execution);
    }

    private void assertCanAccess(WorkflowExecution execution, String username, boolean admin) {
        if (admin) {
            return;
        }
        String triggeredBy = execution.getEvent().getTriggeredBy();
        if (!username.equals(triggeredBy)) {
            throw new AccessDeniedException("You can only view your own executions");
        }
    }
}
