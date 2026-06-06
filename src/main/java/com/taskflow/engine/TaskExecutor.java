package com.taskflow.engine;

import com.taskflow.model.WorkflowTask;

public interface TaskExecutor {

    boolean supports(com.taskflow.model.enums.TaskType taskType);

    TaskResult execute(WorkflowTask task, ExecutionContext context);
}
