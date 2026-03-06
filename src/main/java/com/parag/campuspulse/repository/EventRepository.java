package com.parag.campuspulse.repository;

import com.parag.campuspulse.model.Event;
import com.parag.campuspulse.model.EventStatus;
import com.parag.campuspulse.model.EventCategory;
import com.parag.campuspulse.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {

    // Find by status
    Page<Event> findByStatus(EventStatus status, Pageable pageable);

    List<Event> findByStatus(EventStatus status);

    // Find by category
    Page<Event> findByCategory(EventCategory category, Pageable pageable);

    // Find by creator
    Page<Event> findByCreatedBy(User user, Pageable pageable);

    List<Event> findByCreatedBy(User user);

    // Find published events (for students to browse)
    Page<Event> findByStatusOrderByEventDateTimeDesc(EventStatus status, Pageable pageable);

    // Find upcoming published events
    @Query("SELECT e FROM Event e WHERE e.status = 'PUBLISHED' AND e.eventDateTime > :now ORDER BY e.eventDateTime ASC")
    List<Event> findUpcomingPublishedEvents(@Param("now") LocalDateTime now);

    // Find events by status and category
    Page<Event> findByStatusAndCategory(EventStatus status, EventCategory category, Pageable pageable);

    // Find events created by user with specific status
    Page<Event> findByCreatedByAndStatus(User user, EventStatus status, Pageable pageable);
}