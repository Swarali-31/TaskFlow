package com.taskflow.dto;

import com.taskflow.model.enums.TaskType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class WorkflowTaskRequest {

    @NotNull
    @Min(1)
    private Integer stepOrder;

    @NotBlank
    private String name;

    @NotNull
    private TaskType taskType;

    private String taskConfig;

    @Min(0)
    private Integer maxRetries = 3;

    private Boolean continueOnFailure = false;
}
