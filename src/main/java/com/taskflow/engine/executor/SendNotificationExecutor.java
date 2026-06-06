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
public class SendNotificationExecutor implements TaskExecutor {

    private static final Logger log = LoggerFactory.getLogger(SendNotificationExecutor.class);
    private final ObjectMapper objectMapper;

    public SendNotificationExecutor(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public boolean supports(TaskType taskType) {
        return TaskType.SEND_NOTIFICATION == taskType;
    }

    @Override
    public TaskResult execute(WorkflowTask task, ExecutionContext context) {
        String channel = "email";
        String recipient = "default@taskflow.io";
        String subject = task.getName();

        if (task.getTaskConfig() != null) {
            try {
                JsonNode config = objectMapper.readTree(task.getTaskConfig());
                if (config.has("channel")) channel = config.get("channel").asText();
                if (config.has("recipient")) recipient = config.get("recipient").asText();
                if (config.has("subject")) subject = config.get("subject").asText();
            } catch (Exception ignored) {
                // use defaults
            }
        }

        log.info("[Notification] channel={}, recipient={}, subject={}", channel, recipient, subject);
        context.setVariable("notificationSent", true);
        return TaskResult.success(
                String.format("{\"channel\":\"%s\",\"recipient\":\"%s\",\"subject\":\"%s\",\"sent\":true}",
                        channel, recipient, subject));
    }
}
