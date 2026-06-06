package com.taskflow.engine.executor;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.taskflow.engine.ExecutionContext;
import com.taskflow.engine.TaskExecutor;
import com.taskflow.engine.TaskResult;
import com.taskflow.model.WorkflowTask;
import com.taskflow.model.enums.TaskType;
import org.springframework.stereotype.Component;

@Component
public class ValidatePayloadExecutor implements TaskExecutor {

    private final ObjectMapper objectMapper;

    public ValidatePayloadExecutor(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public boolean supports(TaskType taskType) {
        return TaskType.VALIDATE_PAYLOAD == taskType;
    }

    @Override
    public TaskResult execute(WorkflowTask task, ExecutionContext context) {
        if (task.getTaskConfig() == null || task.getTaskConfig().isBlank()) {
            return TaskResult.success("{\"validated\":true,\"message\":\"No validation rules configured\"}");
        }
        try {
            JsonNode config = objectMapper.readTree(task.getTaskConfig());
            JsonNode payload = context.getData();

            if (config.has("requiredFields")) {
                for (JsonNode field : config.get("requiredFields")) {
                    String fieldName = field.asText();
                    if (!payload.has(fieldName) || payload.get(fieldName).isNull()) {
                        return TaskResult.failure("Missing required field: " + fieldName);
                    }
                }
            }
            context.setVariable("validated", true);
            return TaskResult.success("{\"validated\":true}");
        } catch (Exception e) {
            return TaskResult.failure("Validation error: " + e.getMessage());
        }
    }
}
