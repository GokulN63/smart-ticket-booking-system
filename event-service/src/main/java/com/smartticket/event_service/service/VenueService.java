package com.smartticket.event_service.service;

import com.smartticket.event_service.dto.request.VenueRequest;
import com.smartticket.event_service.dto.response.VenueResponse;
import com.smartticket.event_service.entity.Venue;
import com.smartticket.event_service.repository.VenueRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class VenueService {

    private final VenueRepository venueRepository;

    @Transactional
    public VenueResponse create(VenueRequest request) {

        Venue venue = Venue.builder()
            .name(request.name().trim())
            .address(request.address().trim())
            .city(request.city().trim())
            .capacity(request.capacity())
            .build();

        return toResponse(venueRepository.save(venue));
    }

    public List<VenueResponse> getAll() {

        return venueRepository.findAll()
            .stream()
            .map(this::toResponse)
            .toList();
    }

    private VenueResponse toResponse(Venue venue) {

        return new VenueResponse(
            venue.getId(),
            venue.getName(),
            venue.getAddress(),
            venue.getCity(),
            venue.getCapacity()
        );
    }
}