package com.smartticket.event_service.controller;

import com.smartticket.event_service.dto.request.VenueRequest;
import com.smartticket.event_service.dto.response.VenueResponse;
import com.smartticket.event_service.service.VenueService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/venues")
@RequiredArgsConstructor
public class VenueController {

    private final VenueService venueService;

    @PostMapping
    public ResponseEntity<VenueResponse> create(
            @Valid @RequestBody VenueRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
            .body(venueService.create(request));
    }

    @GetMapping
    public ResponseEntity<List<VenueResponse>> getAll() {

        return ResponseEntity.ok(venueService.getAll());
    }
}