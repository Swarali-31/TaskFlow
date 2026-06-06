package com.taskflow.dto;

import com.taskflow.model.BusinessEvent;
import com.taskflow.model.enums.EventStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class EventResponse {

    private Long id;
    private String eventType;
    private String correlationId;
    private String payload;
    private EventStatus status;
    private String errorMessage;
    private LocalDateTime receivedAt;
    private LocalDateTime processedAt;
    private String triggeredBy;
    private List<ExecutionSummaryResponse> executions;

    public static EventResponse from(BusinessEvent event) {
        return EventResponse.builder()
                .id(event.getId())
                .eventType(event.getEventType())
                .correlationId(event.getCorrelationId())
                .payload(event.getPayload())
                .status(event.getStatus())
                .errorMessage(event.getErrorMessage())
                .receivedAt(event.getReceivedAt())
                .processedAt(event.getProcessedAt())
                .triggeredBy(event.getTriggeredBy())
                .build();
    }
}
