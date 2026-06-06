package com.taskflow.service;

import com.taskflow.dto.WorkflowRequest;
import com.taskflow.dto.WorkflowResponse;
import com.taskflow.exception.ResourceNotFoundException;
import com.taskflow.model.Workflow;
import com.taskflow.model.WorkflowTask;
import com.taskflow.model.enums.WorkflowStatus;
import com.taskflow.repository.WorkflowRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class WorkflowService {

    private final WorkflowRepository workflowRepository;

    public WorkflowService(WorkflowRepository workflowRepository) {
        this.workflowRepository = workflowRepository;
    }

    @Transactional
    public WorkflowResponse createWorkflow(WorkflowRequest request) {
        if (workflowRepository.existsByName(request.getName())) {
            throw new IllegalArgumentException("Workflow with name '" + request.getName() + "' already exists");
        }

        Workflow workflow = Workflow.builder()
                .name(request.getName())
                .description(request.getDescription())
                .eventType(request.getEventType())
                .status(request.getStatus())
                .maxRetries(request.getMaxRetries())
                .build();

        request.getTasks().forEach(taskReq -> {
            WorkflowTask task = WorkflowTask.builder()
                    .stepOrder(taskReq.getStepOrder())
                    .name(taskReq.getName())
                    .taskType(taskReq.getTaskType())
                    .taskConfig(taskReq.getTaskConfig())
                    .maxRetries(taskReq.getMaxRetries())
                    .continueOnFailure(taskReq.getContinueOnFailure())
                    .build();
            workflow.addTask(task);
        });

        return WorkflowResponse.from(workflowRepository.save(workflow));
    }

    @Transactional(readOnly = true)
    public List<WorkflowResponse> getAllWorkflows() {
        return workflowRepository.findAll().stream()
                .map(WorkflowResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public WorkflowResponse getWorkflow(Long id) {
        return WorkflowResponse.from(findWorkflow(id));
    }

    @Transactional(readOnly = true)
    public List<WorkflowResponse> getWorkflowsByEventType(String eventType) {
        return workflowRepository.findByEventTypeAndStatus(eventType,
                        com.taskflow.model.enums.WorkflowStatus.ACTIVE)
                .stream()
                .map(WorkflowResponse::from)
                .toList();
    }

    @Transactional
    public WorkflowResponse updateWorkflowStatus(Long id, com.taskflow.model.enums.WorkflowStatus status) {
        Workflow workflow = findWorkflow(id);
        workflow.setStatus(status);
        return WorkflowResponse.from(workflowRepository.save(workflow));
    }

    @Transactional
    public void deleteWorkflow(Long id) {
        if (!workflowRepository.existsById(id)) {
            throw new ResourceNotFoundException("Workflow not found: " + id);
        }
        workflowRepository.deleteById(id);
    }

    @Transactional
    public WorkflowResponse updateWorkflow(Long id, WorkflowRequest request) {
        Workflow workflow = findWorkflow(id);

        if (!workflow.getName().equals(request.getName())
                && workflowRepository.existsByName(request.getName())) {
            throw new IllegalArgumentException("Workflow with name '" + request.getName() + "' already exists");
        }

        workflow.setName(request.getName());
        workflow.setDescription(request.getDescription());
        workflow.setEventType(request.getEventType());
        workflow.setStatus(request.getStatus());
        workflow.setMaxRetries(request.getMaxRetries());

        workflow.getTasks().clear();
        request.getTasks().forEach(taskReq -> {
            WorkflowTask task = WorkflowTask.builder()
                    .stepOrder(taskReq.getStepOrder())
                    .name(taskReq.getName())
                    .taskType(taskReq.getTaskType())
                    .taskConfig(taskReq.getTaskConfig())
                    .maxRetries(taskReq.getMaxRetries())
                    .continueOnFailure(taskReq.getContinueOnFailure())
                    .build();
            workflow.addTask(task);
        });

        return WorkflowResponse.from(workflowRepository.save(workflow));
    }

    @Transactional(readOnly = true)
    public List<WorkflowResponse> getVisibleWorkflows(boolean admin) {
        if (admin) {
            return getAllWorkflows();
        }
        return workflowRepository.findByStatus(WorkflowStatus.ACTIVE).stream()
                .map(WorkflowResponse::from)
                .toList();
    }

    public Workflow findWorkflow(Long id) {
        return workflowRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Workflow not found: " + id));
    }
}
