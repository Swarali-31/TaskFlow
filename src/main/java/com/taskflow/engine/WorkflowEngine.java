package com.taskflow.engine;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.taskflow.model.*;
import com.taskflow.model.enums.ExecutionStatus;
import com.taskflow.repository.TaskExecutionRepository;
import com.taskflow.repository.WorkflowExecutionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class WorkflowEngine {

    private static final Logger log = LoggerFactory.getLogger(WorkflowEngine.class);

    private final TaskExecutorRegistry executorRegistry;
    private final WorkflowExecutionRepository executionRepository;
    private final TaskExecutionRepository taskExecutionRepository;
    private final ObjectMapper objectMapper;

    public WorkflowEngine(TaskExecutorRegistry executorRegistry,
                          WorkflowExecutionRepository executionRepository,
                          TaskExecutionRepository taskExecutionRepository,
                          ObjectMapper objectMapper) {
        this.executorRegistry = executorRegistry;
        this.executionRepository = executionRepository;
        this.taskExecutionRepository = taskExecutionRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public WorkflowExecution execute(Workflow workflow, BusinessEvent event) {
        WorkflowExecution execution = WorkflowExecution.builder()
                .workflow(workflow)
                .event(event)
                .status(ExecutionStatus.RUNNING)
                .contextData(event.getPayload())
                .build();

        List<WorkflowTask> tasks = workflow.getTasks();
        for (WorkflowTask task : tasks) {
            TaskExecution taskExecution = TaskExecution.builder()
                    .workflowExecution(execution)
                    .workflowTask(task)
                    .status(ExecutionStatus.PENDING)
                    .build();
            execution.addTaskExecution(taskExecution);
        }

        execution = executionRepository.save(execution);
        return runExecution(execution);
    }

    @Transactional
    public WorkflowExecution retryExecution(Long executionId) {
        WorkflowExecution execution = executionRepository.findById(executionId)
                .orElseThrow(() -> new IllegalArgumentException("Execution not found: " + executionId));

        if (execution.getStatus() != ExecutionStatus.FAILED) {
            throw new IllegalStateException("Only failed executions can be retried");
        }

        execution.setStatus(ExecutionStatus.RUNNING);
        execution.setErrorMessage(null);
        execution.setCompletedAt(null);
        return runExecution(executionRepository.save(execution));
    }

    private WorkflowExecution runExecution(WorkflowExecution execution) {
        ExecutionContext context = new ExecutionContext(objectMapper, execution.getContextData());
        List<TaskExecution> taskExecutions = execution.getTaskExecutions();

        for (TaskExecution taskExecution : taskExecutions) {
            if (taskExecution.getStatus() == ExecutionStatus.COMPLETED) {
                continue;
            }

            WorkflowTask task = taskExecution.getWorkflowTask();
            taskExecution.setStatus(ExecutionStatus.RUNNING);
            taskExecution.setInputData(context.toJson());
            taskExecutionRepository.save(taskExecution);

            TaskResult result = executeWithRetry(task, context, taskExecution);

            if (result.isSuccess()) {
                taskExecution.setStatus(ExecutionStatus.COMPLETED);
                taskExecution.setOutputData(result.getOutput());
                taskExecution.setCompletedAt(LocalDateTime.now());
                execution.setContextData(context.toJson());
            } else {
                taskExecution.setStatus(ExecutionStatus.FAILED);
                taskExecution.setErrorMessage(result.getErrorMessage());
                taskExecution.setCompletedAt(LocalDateTime.now());
                taskExecutionRepository.save(taskExecution);

                if (!Boolean.TRUE.equals(task.getContinueOnFailure())) {
                    execution.setStatus(ExecutionStatus.FAILED);
                    execution.setErrorMessage("Task '" + task.getName() + "' failed: " + result.getErrorMessage());
                    execution.setCompletedAt(LocalDateTime.now());
                    return executionRepository.save(execution);
                }
                taskExecution.setStatus(ExecutionStatus.SKIPPED);
            }
            taskExecutionRepository.save(taskExecution);
        }

        execution.setStatus(ExecutionStatus.COMPLETED);
        execution.setContextData(context.toJson());
        execution.setCompletedAt(LocalDateTime.now());
        log.info("Workflow execution {} completed successfully", execution.getId());
        return executionRepository.save(execution);
    }

    private TaskResult executeWithRetry(WorkflowTask task, ExecutionContext context, TaskExecution taskExecution) {
        TaskExecutor executor = executorRegistry.getExecutor(task.getTaskType());
        int maxRetries = task.getMaxRetries() != null ? task.getMaxRetries() : 0;
        int attempt = 0;
        TaskResult result;

        do {
            if (attempt > 0) {
                log.info("Retrying task '{}' (attempt {}/{})", task.getName(), attempt, maxRetries);
            }
            result = executor.execute(task, context);
            taskExecution.setRetryAttempt(attempt);
            attempt++;
        } while (!result.isSuccess() && attempt <= maxRetries);

        return result;
    }
}
