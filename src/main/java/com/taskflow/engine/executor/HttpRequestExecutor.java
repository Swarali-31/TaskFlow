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

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

@Component
public class HttpRequestExecutor implements TaskExecutor {

    private static final Logger log = LoggerFactory.getLogger(HttpRequestExecutor.class);
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;

    public HttpRequestExecutor(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    @Override
    public boolean supports(TaskType taskType) {
        return TaskType.HTTP_REQUEST == taskType;
    }

    @Override
    public TaskResult execute(WorkflowTask task, ExecutionContext context) {
        if (task.getTaskConfig() == null || task.getTaskConfig().isBlank()) {
            return TaskResult.failure("HTTP task requires taskConfig with url");
        }
        try {
            JsonNode config = objectMapper.readTree(task.getTaskConfig());
            String url = config.get("url").asText();
            String method = config.has("method") ? config.get("method").asText() : "GET";
            String body = config.has("body") ? config.get("body").asText() : context.toJson();

            HttpRequest.Builder builder = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(30));

            switch (method.toUpperCase()) {
                case "POST" -> builder.POST(HttpRequest.BodyPublishers.ofString(body))
                        .header("Content-Type", "application/json");
                case "PUT" -> builder.PUT(HttpRequest.BodyPublishers.ofString(body))
                        .header("Content-Type", "application/json");
                case "DELETE" -> builder.DELETE();
                default -> builder.GET();
            }

            HttpResponse<String> response = httpClient.send(builder.build(),
                    HttpResponse.BodyHandlers.ofString());

            String output = String.format(
                    "{\"statusCode\":%d,\"body\":%s}",
                    response.statusCode(),
                    objectMapper.writeValueAsString(response.body()));

            if (response.statusCode() >= 400) {
                return TaskResult.failure("HTTP " + response.statusCode() + ": " + response.body());
            }

            context.setVariable("httpStatusCode", response.statusCode());
            return TaskResult.success(output);
        } catch (Exception e) {
            log.error("HTTP request failed for task {}", task.getName(), e);
            return TaskResult.failure("HTTP request failed: " + e.getMessage());
        }
    }
}
