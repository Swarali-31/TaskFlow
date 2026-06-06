package com.taskflow.service;

import com.taskflow.dto.EventRequest;
import com.taskflow.dto.EventResponse;
import com.taskflow.model.enums.EventStatus;
import com.taskflow.model.enums.ExecutionStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class EventServiceTest {

    @Autowired
    private EventService eventService;

    @Test
    void processPaymentEventExecutesWorkflow() {
        EventRequest request = new EventRequest();
        request.setEventType("PAYMENT_RECEIVED");
        request.setCorrelationId("payment-123");
        request.setPayload("{\"paymentId\":\"PAY-001\",\"accountId\":\"ACC-42\",\"amount\":99.99}");

        EventResponse response = eventService.processEvent(request, "user");

        assertThat(response.getStatus()).isEqualTo(EventStatus.PROCESSED);
        assertThat(response.getExecutions()).hasSize(1);
        assertThat(response.getExecutions().get(0).getStatus()).isEqualTo(ExecutionStatus.COMPLETED);
        assertThat(response.getTriggeredBy()).isEqualTo("user");
    }

    @Test
    void processUnknownEventTypeStillSucceeds() {
        EventRequest request = new EventRequest();
        request.setEventType("UNKNOWN_EVENT");
        request.setPayload("{}");

        EventResponse response = eventService.processEvent(request, "user");

        assertThat(response.getStatus()).isEqualTo(EventStatus.PROCESSED);
        assertThat(response.getExecutions()).isEmpty();
    }
}
