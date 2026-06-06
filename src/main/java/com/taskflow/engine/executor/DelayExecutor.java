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
public class DelayExecutor implements TaskExecutor {

    private final ObjectMapper objectMapper;

    public DelayExecutor(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public boolean supports(TaskType taskType) {
        return TaskType.DELAY == taskType;
    }

    @Override
    public TaskResult execute(WorkflowTask task, ExecutionContext context) {
        long delayMs = 1000;
        if (task.getTaskConfig() != null) {
            try {
                JsonNode config = objectMapper.readTree(task.getTaskConfig());
                if (config.has("delayMs")) {
                    delayMs = config.get("delayMs").asLong();
                }
            } catch (Exception ignored) {
                // use default
            }
        }
        try {
            Thread.sleep(delayMs);
            return TaskResult.success("{\"delayedMs\":" + delayMs + "}");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return TaskResult.failure("Delay interrupted: " + e.getMessage());
        }
    }
}
