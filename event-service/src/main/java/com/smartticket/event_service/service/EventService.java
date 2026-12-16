package com.smartticket.event_service.service;

import com.smartticket.event_service.dto.request.EventRequest;
import com.smartticket.event_service.dto.response.EventResponse;
import com.smartticket.event_service.entity.*;
import com.smartticket.event_service.enums.EventStatus;
import com.smartticket.event_service.exception.*;
import com.smartticket.event_service.mapper.EventMapper;
import com.smartticket.event_service.repository.*;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EventService {

    private final EventRepository eventRepository;
    private final CategoryRepository categoryRepository;
    private final VenueRepository venueRepository;
    private final EventMapper eventMapper;

    @Transactional
    public EventResponse createEvent(EventRequest request) {

        Event event = new Event();

        applyRequest(event, request);

        event.setStatus(EventStatus.DRAFT);

        return eventMapper.toResponse(
            eventRepository.saveAndFlush(event)
        );
    }

    public EventResponse getEventById(Long id) {

        Event event = findEvent(id);

        if (event.getStatus() != EventStatus.PUBLISHED) {
            throw new ResourceNotFoundException(
                "Published event not found: " + id
            );
        }

        return eventMapper.toResponse(event);
    }

    public EventResponse getAdminEventById(Long id) {

        return eventMapper.toResponse(findEvent(id));
    }

    public Page<EventResponse> getAllEvents(
            Long categoryId,
            String keyword,
            int page,
            int size) {

        if (page < 0 || size < 1 || size > 100) {
            throw new BusinessException(
                "Invalid pagination parameters"
            );
        }

        Pageable pageable = PageRequest.of(
            page,
            size,
            Sort.by("startTime").ascending()
                .and(Sort.by("id").ascending())
        );

        return eventRepository.searchEvents(
            EventStatus.PUBLISHED,
            Instant.now(),
            categoryId,
            keyword,
            pageable
        ).map(eventMapper::toResponse);
    }

    @Transactional
    public EventResponse updateEvent(
            Long id,
            EventRequest request) {

        Event event = findEvent(id);

        if (event.getStatus() != EventStatus.DRAFT) {
            throw new BusinessException(
                "Only draft events can be updated"
            );
        }

        applyRequest(event, request);

        return eventMapper.toResponse(
            eventRepository.saveAndFlush(event)
        );
    }

    @Transactional
    public EventResponse publishEvent(Long id) {

        Event event = findEvent(id);

        if (event.getStatus() != EventStatus.DRAFT) {
            throw new BusinessException(
                "Only draft events can be published"
            );
        }

        if (!event.getStartTime().isAfter(Instant.now())) {
            throw new BusinessException(
                "Cannot publish an event with a past start time"
            );
        }

        event.setStatus(EventStatus.PUBLISHED);

        return eventMapper.toResponse(
            eventRepository.saveAndFlush(event)
        );
    }

    @Transactional
    public EventResponse cancelEvent(Long id) {

        Event event = findEvent(id);

        if (event.getStatus() == EventStatus.CANCELLED) {
            return eventMapper.toResponse(event);
        }

        if (event.getStatus() == EventStatus.COMPLETED
                || !event.getStartTime().isAfter(Instant.now())) {

            throw new BusinessException(
                "Started or completed events cannot be cancelled"
            );
        }

        event.setStatus(EventStatus.CANCELLED);

        return eventMapper.toResponse(
            eventRepository.saveAndFlush(event)
        );
    }

    private Event findEvent(Long id) {

        return eventRepository.findById(id)
            .orElseThrow(() ->
                new ResourceNotFoundException(
                    "Event not found: " + id
                )
            );
    }

    private void applyRequest(
            Event event,
            EventRequest request) {

        if (!request.startTime().isAfter(Instant.now())) {
            throw new BusinessException(
                "Start time must be in the future"
            );
        }

        if (!request.endTime().isAfter(request.startTime())) {
            throw new BusinessException(
                "End time must be after start time"
            );
        }

        Category category = categoryRepository
            .findById(request.categoryId())
            .orElseThrow(() ->
                new ResourceNotFoundException(
                    "Category not found"
                )
            );

        Venue venue = venueRepository
            .findById(request.venueId())
            .orElseThrow(() ->
                new ResourceNotFoundException(
                    "Venue not found"
                )
            );

        if (request.totalTickets() > venue.getCapacity()) {
            throw new BusinessException(
                "Total tickets cannot exceed venue capacity"
            );
        }

        event.setTitle(request.title().trim());
        event.setDescription(request.description());
        event.setCategory(category);
        event.setVenue(venue);
        event.setStartTime(request.startTime());
        event.setEndTime(request.endTime());
        event.setTicketPrice(request.ticketPrice());
        event.setTotalTickets(request.totalTickets());
    }
}