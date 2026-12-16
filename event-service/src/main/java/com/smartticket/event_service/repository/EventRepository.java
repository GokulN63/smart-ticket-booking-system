package com.smartticket.event_service.repository;

import com.smartticket.event_service.entity.Event;
import com.smartticket.event_service.enums.EventStatus;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.time.Instant;

public interface EventRepository
        extends JpaRepository<Event, Long> {

    @EntityGraph(attributePaths = {"category", "venue"})
    @Query("""
        SELECT e FROM Event e
        WHERE e.status = :status
        AND e.startTime > :now
        AND (:categoryId IS NULL
             OR e.category.id = :categoryId)
        AND (:keyword IS NULL
             OR LOWER(e.title) LIKE
                LOWER(CONCAT('%', :keyword, '%')))
        """)
    Page<Event> searchEvents(
        @Param("status") EventStatus status,
        @Param("now") Instant now,
        @Param("categoryId") Long categoryId,
        @Param("keyword") String keyword,
        Pageable pageable
    );
}