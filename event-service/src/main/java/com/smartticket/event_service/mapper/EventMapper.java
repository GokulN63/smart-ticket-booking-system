package com.smartticket.event_service.mapper;

import com.smartticket.event_service.dto.response.*;
import com.smartticket.event_service.entity.*;

import org.springframework.stereotype.Component;

@Component
public class EventMapper {

    public EventResponse toResponse(Event event) {

        Category category = event.getCategory();
        Venue venue = event.getVenue();

        return new EventResponse(
            event.getId(),
            event.getTitle(),
            event.getDescription(),

            new CategoryResponse(
                category.getId(),
                category.getName(),
                category.getDescription()
            ),

            new VenueResponse(
                venue.getId(),
                venue.getName(),
                venue.getAddress(),
                venue.getCity(),
                venue.getCapacity()
            ),

            event.getStartTime(),
            event.getEndTime(),
            event.getTicketPrice(),
            event.getTotalTickets(),
            event.getStatus(),
            event.getCreatedAt(),
            event.getUpdatedAt()
        );
    }
}