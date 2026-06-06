package com.taskflow.dto;

import com.taskflow.model.enums.WorkflowStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class WorkflowRequest {

    @NotBlank
    private String name;

    private String description;

    @NotBlank
    private String eventType;

    private WorkflowStatus status = WorkflowStatus.ACTIVE;

    private Integer maxRetries = 3;

    @NotEmpty
    @Valid
    private List<WorkflowTaskRequest> tasks;
}
