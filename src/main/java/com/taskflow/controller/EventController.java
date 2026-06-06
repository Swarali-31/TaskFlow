package com.taskflow.controller;

import com.taskflow.dto.EventRequest;
import com.taskflow.dto.EventResponse;
import com.taskflow.security.SecurityUtils;
import com.taskflow.service.EventService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/events")
public class EventController {

    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    @PostMapping
    public ResponseEntity<EventResponse> processEvent(@Valid @RequestBody EventRequest request) {
        String username = SecurityUtils.currentUsername();
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(eventService.processEvent(request, username));
    }

    @GetMapping
    public ResponseEntity<List<EventResponse>> getAllEvents() {
        return ResponseEntity.ok(eventService.getAllEvents(
                SecurityUtils.currentUsername(),
                SecurityUtils.isAdmin()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<EventResponse> getEvent(@PathVariable Long id) {
        return ResponseEntity.ok(eventService.getEvent(
                id,
                SecurityUtils.currentUsername(),
                SecurityUtils.isAdmin()));
    }
}
