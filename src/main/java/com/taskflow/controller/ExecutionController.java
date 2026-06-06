package com.taskflow.controller;

import com.taskflow.dto.ExecutionDetailResponse;
import com.taskflow.dto.ExecutionSummaryResponse;
import com.taskflow.model.enums.ExecutionStatus;
import com.taskflow.security.SecurityUtils;
import com.taskflow.service.ExecutionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/executions")
public class ExecutionController {

    private final ExecutionService executionService;

    public ExecutionController(ExecutionService executionService) {
        this.executionService = executionService;
    }

    @GetMapping
    public ResponseEntity<List<ExecutionSummaryResponse>> getAllExecutions() {
        return ResponseEntity.ok(executionService.getAllExecutions(
                SecurityUtils.currentUsername(),
                SecurityUtils.isAdmin()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ExecutionDetailResponse> getExecution(@PathVariable Long id) {
        return ResponseEntity.ok(executionService.getExecution(
                id,
                SecurityUtils.currentUsername(),
                SecurityUtils.isAdmin()));
    }

    @GetMapping("/workflow/{workflowId}")
    public ResponseEntity<List<ExecutionSummaryResponse>> getByWorkflow(@PathVariable Long workflowId) {
        return ResponseEntity.ok(executionService.getExecutionsByWorkflow(workflowId));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<ExecutionSummaryResponse>> getByStatus(@PathVariable ExecutionStatus status) {
        return ResponseEntity.ok(executionService.getExecutionsByStatus(status));
    }

    @PostMapping("/{id}/retry")
    public ResponseEntity<ExecutionDetailResponse> retryExecution(@PathVariable Long id) {
        return ResponseEntity.ok(executionService.retryExecution(id));
    }
}
