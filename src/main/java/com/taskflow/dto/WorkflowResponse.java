package com.taskflow.dto;

import com.taskflow.model.Workflow;
import com.taskflow.model.enums.WorkflowStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class WorkflowResponse {

    private Long id;
    private String name;
    private String description;
    private String eventType;
    private WorkflowStatus status;
    private Integer maxRetries;
    private List<WorkflowTaskResponse> tasks;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static WorkflowResponse from(Workflow workflow) {
        return WorkflowResponse.builder()
                .id(workflow.getId())
                .name(workflow.getName())
                .description(workflow.getDescription())
                .eventType(workflow.getEventType())
                .status(workflow.getStatus())
                .maxRetries(workflow.getMaxRetries())
                .tasks(workflow.getTasks().stream().map(WorkflowTaskResponse::from).toList())
                .createdAt(workflow.getCreatedAt())
                .updatedAt(workflow.getUpdatedAt())
                .build();
    }
}
