package com.taskflow.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class EventRequest {

    @NotBlank
    private String eventType;

    private String correlationId;

    private String payload;
}
