package com.smartticket.event_service.controller;

import com.smartticket.event_service.dto.request.EventRequest;
import com.smartticket.event_service.dto.response.EventResponse;
import com.smartticket.event_service.service.EventService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/events")
@RequiredArgsConstructor
public class EventController {

    private final EventService eventService;

    @PostMapping
    public ResponseEntity<EventResponse> createEvent(
            @Valid @RequestBody EventRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
            .body(eventService.createEvent(request));
    }

    @GetMapping
    public ResponseEntity<Page<EventResponse>> getAllEvents(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return ResponseEntity.ok(
            eventService.getAllEvents(
                categoryId, keyword, page, size
            )
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<EventResponse> getEventById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
            eventService.getEventById(id)
        );
    }

    @GetMapping("/admin/{id}")
    public ResponseEntity<EventResponse> getAdminEvent(
            @PathVariable Long id) {

        return ResponseEntity.ok(
            eventService.getAdminEventById(id)
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<EventResponse> updateEvent(
            @PathVariable Long id,
            @Valid @RequestBody EventRequest request) {

        return ResponseEntity.ok(
            eventService.updateEvent(id, request)
        );
    }

    @PatchMapping("/{id}/publish")
    public ResponseEntity<EventResponse> publishEvent(
            @PathVariable Long id) {

        return ResponseEntity.ok(
            eventService.publishEvent(id)
        );
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<EventResponse> cancelEvent(
            @PathVariable Long id) {

        return ResponseEntity.ok(
            eventService.cancelEvent(id)
        );
    }
}
