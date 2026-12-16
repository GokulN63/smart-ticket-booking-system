package com.smartticket.event_service.repository;

import com.smartticket.event_service.entity.Venue;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VenueRepository
        extends JpaRepository<Venue, Long> {
}