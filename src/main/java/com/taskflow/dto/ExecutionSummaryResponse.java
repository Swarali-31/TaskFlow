package com.taskflow.dto;

import com.taskflow.model.WorkflowExecution;
import com.taskflow.model.enums.ExecutionStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class ExecutionSummaryResponse {

    private Long id;
    private Long workflowId;
    private String workflowName;
    private Long eventId;
    private ExecutionStatus status;
    private String errorMessage;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;

    public static ExecutionSummaryResponse from(WorkflowExecution execution) {
        return ExecutionSummaryResponse.builder()
                .id(execution.getId())
                .workflowId(execution.getWorkflow().getId())
                .workflowName(execution.getWorkflow().getName())
                .eventId(execution.getEvent() != null ? execution.getEvent().getId() : null)
                .status(execution.getStatus())
                .errorMessage(execution.getErrorMessage())
                .startedAt(execution.getStartedAt())
                .completedAt(execution.getCompletedAt())
                .build();
    }
}
