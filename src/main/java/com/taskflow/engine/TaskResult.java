package com.taskflow.engine;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TaskResult {

    private boolean success;
    private String output;
    private String errorMessage;

    public static TaskResult success(String output) {
        return TaskResult.builder().success(true).output(output).build();
    }

    public static TaskResult failure(String errorMessage) {
        return TaskResult.builder().success(false).errorMessage(errorMessage).build();
    }
}
