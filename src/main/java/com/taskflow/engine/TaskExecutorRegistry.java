package com.taskflow.engine;

import com.taskflow.model.enums.TaskType;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class TaskExecutorRegistry {

    private final List<TaskExecutor> executors;

    public TaskExecutorRegistry(List<TaskExecutor> executors) {
        this.executors = executors;
    }

    public TaskExecutor getExecutor(TaskType taskType) {
        return executors.stream()
                .filter(e -> e.supports(taskType))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "No executor found for task type: " + taskType));
    }
}
