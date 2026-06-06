package com.taskflow.engine.executor;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.taskflow.engine.ExecutionContext;
import com.taskflow.engine.TaskExecutor;
import com.taskflow.engine.TaskResult;
import com.taskflow.model.WorkflowTask;
import com.taskflow.model.enums.TaskType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class LogMessageExecutor implements TaskExecutor {

    private static final Logger log = LoggerFactory.getLogger(LogMessageExecutor.class);
    private final ObjectMapper objectMapper;

    public LogMessageExecutor(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public boolean supports(TaskType taskType) {
        return TaskType.LOG_MESSAGE == taskType;
    }

    @Override
    public TaskResult execute(WorkflowTask task, ExecutionContext context) {
        String message = task.getName();
        if (task.getTaskConfig() != null && !task.getTaskConfig().isBlank()) {
            try {
                JsonNode config = objectMapper.readTree(task.getTaskConfig());
                if (config.has("message")) {
                    message = config.get("message").asText();
                }
            } catch (Exception ignored) {
                message = task.getTaskConfig();
            }
        }
        log.info("[Workflow Task] {}: {}", task.getName(), message);
        context.setVariable("lastLogMessage", message);
        return TaskResult.success("{\"logged\":\"" + message.replace("\"", "\\\"") + "\"}");
    }
}
