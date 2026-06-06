package com.taskflow.dto;

import com.taskflow.model.WorkflowExecution;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class ExecutionDetailResponse {

    private ExecutionSummaryResponse summary;
    private String contextData;
    private List<TaskExecutionResponse> taskExecutions;

    public static ExecutionDetailResponse from(WorkflowExecution execution) {
        return ExecutionDetailResponse.builder()
                .summary(ExecutionSummaryResponse.from(execution))
                .contextData(execution.getContextData())
                .taskExecutions(execution.getTaskExecutions().stream()
                        .map(TaskExecutionResponse::from)
                        .toList())
                .build();
    }
}
