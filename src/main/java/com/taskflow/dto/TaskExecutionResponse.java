package com.taskflow.dto;

import com.taskflow.model.TaskExecution;
import com.taskflow.model.enums.ExecutionStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class TaskExecutionResponse {

    private Long id;
    private Long workflowTaskId;
    private String taskName;
    private Integer stepOrder;
    private ExecutionStatus status;
    private String inputData;
    private String outputData;
    private String errorMessage;
    private Integer retryAttempt;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;

    public static TaskExecutionResponse from(TaskExecution execution) {
        return TaskExecutionResponse.builder()
                .id(execution.getId())
                .workflowTaskId(execution.getWorkflowTask().getId())
                .taskName(execution.getWorkflowTask().getName())
                .stepOrder(execution.getWorkflowTask().getStepOrder())
                .status(execution.getStatus())
                .inputData(execution.getInputData())
                .outputData(execution.getOutputData())
                .errorMessage(execution.getErrorMessage())
                .retryAttempt(execution.getRetryAttempt())
                .startedAt(execution.getStartedAt())
                .completedAt(execution.getCompletedAt())
                .build();
    }
}
