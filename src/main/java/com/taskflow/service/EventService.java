package com.taskflow.service;

import com.taskflow.dto.EventRequest;
import com.taskflow.dto.EventResponse;
import com.taskflow.dto.ExecutionSummaryResponse;
import com.taskflow.engine.WorkflowEngine;
import com.taskflow.exception.ResourceNotFoundException;
import com.taskflow.model.BusinessEvent;
import com.taskflow.model.Workflow;
import com.taskflow.model.WorkflowExecution;
import com.taskflow.model.enums.EventStatus;
import com.taskflow.model.enums.WorkflowStatus;
import com.taskflow.repository.BusinessEventRepository;
import com.taskflow.repository.WorkflowExecutionRepository;
import com.taskflow.repository.WorkflowRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class EventService {

    private static final Logger log = LoggerFactory.getLogger(EventService.class);

    private final BusinessEventRepository eventRepository;
    private final WorkflowRepository workflowRepository;
    private final WorkflowExecutionRepository executionRepository;
    private final WorkflowEngine workflowEngine;

    public EventService(BusinessEventRepository eventRepository,
                        WorkflowRepository workflowRepository,
                        WorkflowExecutionRepository executionRepository,
                        WorkflowEngine workflowEngine) {
        this.eventRepository = eventRepository;
        this.workflowRepository = workflowRepository;
        this.executionRepository = executionRepository;
        this.workflowEngine = workflowEngine;
    }

    @Transactional
    public EventResponse processEvent(EventRequest request, String username) {
        BusinessEvent event = BusinessEvent.builder()
                .eventType(request.getEventType())
                .correlationId(request.getCorrelationId())
                .payload(request.getPayload())
                .status(EventStatus.PROCESSING)
                .triggeredBy(username)
                .build();
        event = eventRepository.save(event);

        List<Workflow> workflows = workflowRepository
                .findByEventTypeAndStatus(request.getEventType(), WorkflowStatus.ACTIVE);

        if (workflows.isEmpty()) {
            log.warn("No active workflows found for event type: {}", request.getEventType());
            event.setStatus(EventStatus.PROCESSED);
            event.setProcessedAt(LocalDateTime.now());
            eventRepository.save(event);
            EventResponse response = EventResponse.from(event);
            response.setExecutions(List.of());
            return response;
        }

        List<ExecutionSummaryResponse> executions = new ArrayList<>();
        boolean anyFailed = false;

        for (Workflow workflow : workflows) {
            try {
                WorkflowExecution execution = workflowEngine.execute(workflow, event);
                executions.add(ExecutionSummaryResponse.from(execution));
                if (execution.getStatus() == com.taskflow.model.enums.ExecutionStatus.FAILED) {
                    anyFailed = true;
                }
            } catch (Exception e) {
                log.error("Failed to execute workflow {} for event {}", workflow.getName(), event.getId(), e);
                anyFailed = true;
            }
        }

        event.setStatus(anyFailed ? EventStatus.FAILED : EventStatus.PROCESSED);
        event.setProcessedAt(LocalDateTime.now());
        if (anyFailed) {
            event.setErrorMessage("One or more workflow executions failed");
        }
        eventRepository.save(event);

        EventResponse response = EventResponse.from(event);
        response.setExecutions(executions);
        return response;
    }

    @Transactional(readOnly = true)
    public List<EventResponse> getAllEvents(String username, boolean admin) {
        List<BusinessEvent> events = admin
                ? eventRepository.findAllByOrderByReceivedAtDesc()
                : eventRepository.findByTriggeredByOrderByReceivedAtDesc(username);
        return events.stream()
                .map(EventResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public EventResponse getEvent(Long id, String username, boolean admin) {
        BusinessEvent event = eventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found: " + id));

        if (!admin && !username.equals(event.getTriggeredBy())) {
            throw new AccessDeniedException("You can only view your own events");
        }

        EventResponse response = EventResponse.from(event);
        List<ExecutionSummaryResponse> executions = executionRepository.findByEventId(id).stream()
                .map(ExecutionSummaryResponse::from)
                .toList();
        response.setExecutions(executions);
        return response;
    }
}
