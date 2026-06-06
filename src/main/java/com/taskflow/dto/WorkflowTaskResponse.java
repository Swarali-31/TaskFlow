package com.taskflow.dto;

import com.taskflow.model.WorkflowTask;
import com.taskflow.model.enums.TaskType;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class WorkflowTaskResponse {

    private Long id;
    private Integer stepOrder;
    private String name;
    private TaskType taskType;
    private String taskConfig;
    private Integer maxRetries;
    private Boolean continueOnFailure;

    public static WorkflowTaskResponse from(WorkflowTask task) {
        return WorkflowTaskResponse.builder()
                .id(task.getId())
                .stepOrder(task.getStepOrder())
                .name(task.getName())
                .taskType(task.getTaskType())
                .taskConfig(task.getTaskConfig())
                .maxRetries(task.getMaxRetries())
                .continueOnFailure(task.getContinueOnFailure())
                .build();
    }
}
