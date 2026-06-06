package com.taskflow.repository;

import com.taskflow.model.BusinessEvent;
import com.taskflow.model.enums.EventStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BusinessEventRepository extends JpaRepository<BusinessEvent, Long> {

    List<BusinessEvent> findAllByOrderByReceivedAtDesc();

    List<BusinessEvent> findByEventType(String eventType);

    List<BusinessEvent> findByStatus(EventStatus status);

    List<BusinessEvent> findByTriggeredByOrderByReceivedAtDesc(String triggeredBy);

    Optional<BusinessEvent> findByCorrelationId(String correlationId);
}
