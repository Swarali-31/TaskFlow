package com.taskflow.engine.executor;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.taskflow.engine.ExecutionContext;
import com.taskflow.engine.TaskExecutor;
import com.taskflow.engine.TaskResult;
import com.taskflow.model.WorkflowTask;
import com.taskflow.model.enums.TaskType;
import org.springframework.stereotype.Component;

@Component
public class TransformDataExecutor implements TaskExecutor {

    private final ObjectMapper objectMapper;

    public TransformDataExecutor(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public boolean supports(TaskType taskType) {
        return TaskType.TRANSFORM_DATA == taskType;
    }

    @Override
    public TaskResult execute(WorkflowTask task, ExecutionContext context) {
        try {
            ObjectNode result = objectMapper.createObjectNode();
            result.set("source", context.getData());

            if (task.getTaskConfig() != null && !task.getTaskConfig().isBlank()) {
                JsonNode config = objectMapper.readTree(task.getTaskConfig());
                if (config.has("addFields") && config.get("addFields").isObject()) {
                    config.get("addFields").fields().forEachRemaining(entry ->
                            result.put(entry.getKey(), entry.getValue().asText()));
                }
                if (config.has("outputField")) {
                    String outputField = config.get("outputField").asText();
                    context.setVariable(outputField, result.toString());
                }
            }

            String output = objectMapper.writeValueAsString(result);
            return TaskResult.success(output);
        } catch (Exception e) {
            return TaskResult.failure("Transform error: " + e.getMessage());
        }
    }
}
