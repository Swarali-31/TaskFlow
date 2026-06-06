package com.taskflow.repository;

import com.taskflow.model.Workflow;
import com.taskflow.model.enums.WorkflowStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WorkflowRepository extends JpaRepository<Workflow, Long> {

    Optional<Workflow> findByName(String name);

    List<Workflow> findByEventTypeAndStatus(String eventType, WorkflowStatus status);

    List<Workflow> findByStatus(WorkflowStatus status);

    boolean existsByName(String name);
}
