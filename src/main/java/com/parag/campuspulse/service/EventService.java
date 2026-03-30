package com.parag.campuspulse.service;

import com.parag.campuspulse.model.*;
import com.parag.campuspulse.repository.EventRepository;
import com.parag.campuspulse.repository.EventCategoryRepository;
import com.parag.campuspulse.repository.VenueRepository;
import com.parag.campuspulse.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Service for event management operations.
 */
@Service
public class EventService {

    private final EventRepository eventRepository;
    private final VenueRepository venueRepository;
    private final EventCategoryRepository categoryRepository;
    private final UserRepository userRepository;

    @Autowired
    public EventService(EventRepository eventRepository,
                        VenueRepository venueRepository,
                        EventCategoryRepository categoryRepository,
                        UserRepository userRepository) {
        this.eventRepository = eventRepository;
        this.venueRepository = venueRepository;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
    }

    // ==========================================
    // CREATE EVENT
    // ==========================================

    /**
     * Create a new event (status: DRAFT).
     */
    @Transactional
    public Event createEvent(
            String title,
            String description,
            LocalDateTime eventDateTime,
            Long venueId,
            String customLocation,
            Integer capacity,
            Long primaryCategoryId,
            Long secondaryCategoryId,
            Long tertiaryCategoryId,
            LocalDateTime registrationDeadline,
            String tags,
            Long createdById) {

        // Validate: Must have either venue OR custom location
        if (venueId == null && (customLocation == null || customLocation.isEmpty())) {
            throw new RuntimeException("Event must have either a venue or custom location");
        }

        // Get creator
        User creator = userRepository.findById(createdById)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Get category
        EventCategory primaryCategory = categoryRepository.findById(primaryCategoryId)
                .orElseThrow(() -> new RuntimeException("Primary category not found"));

        // Create event
        Event event = new Event();
        event.setTitle(title);
        event.setDescription(description);
        event.setEventDateTime(eventDateTime);
        event.setCreatedBy(creator);
        event.setPrimaryCategory(primaryCategory);

        // Optional secondary category
        if (secondaryCategoryId != null) {
            EventCategory secondaryCategory = categoryRepository.findById(secondaryCategoryId)
                    .orElseThrow(() -> new RuntimeException("Secondary category not found"));
            event.setSecondaryCategory(secondaryCategory);
        }

        // Optional tertiary category
        if (tertiaryCategoryId != null) {
            EventCategory tertiaryCategory = categoryRepository.findById(tertiaryCategoryId)
                    .orElseThrow(() -> new RuntimeException("Tertiary category not found"));
            event.setTertiaryCategory(tertiaryCategory);
        }

        // Venue or custom location
        if (venueId != null) {
            Venue venue = venueRepository.findById(venueId)
                    .orElseThrow(() -> new RuntimeException("Venue not found"));
            event.setVenue(venue);

            // Default capacity to venue capacity if not provided
            if (capacity == null) {
                event.setCapacity(venue.getCapacity() != null ? venue.getCapacity() : 100);
            } else {
                // Validate capacity doesn't exceed venue capacity
                if (venue.getCapacity() != null && capacity > venue.getCapacity()) {
                    throw new RuntimeException(
                            "Event capacity (" + capacity + ") cannot exceed venue capacity (" + venue.getCapacity() + ")"
                    );
                }
                event.setCapacity(capacity);
            }
        } else {
            event.setCustomLocation(customLocation);
            // For custom locations, capacity must be provided
            if (capacity == null) {
                throw new RuntimeException("Capacity must be provided for custom locations");
            }
            event.setCapacity(capacity);
        }

        event.setRegistrationDeadline(registrationDeadline);
        event.setTags(tags);
        event.setStatus(EventStatus.DRAFT);

        Event savedEvent = eventRepository.save(event);

        System.out.println("✅ Event created: " + title + " (ID: " + savedEvent.getId() + ")");
        return savedEvent;
    }

    // ==========================================
    // UPDATE EVENT
    // ==========================================

    /**
     * Update event (only allowed if status = DRAFT or REJECTED).
     */
    @Transactional
    public Event updateEvent(
            Long eventId,
            String title,
            String description,
            LocalDateTime eventDateTime,
            Long venueId,
            String customLocation,
            Integer capacity,
            Long primaryCategoryId,
            Long secondaryCategoryId,
            Long tertiaryCategoryId,
            LocalDateTime registrationDeadline,
            String tags) {

        Event event = getEventById(eventId);

        // Validate: Can only edit DRAFT or REJECTED events
        if (!event.canBeEdited()) {
            throw new RuntimeException(
                    "Cannot edit event in status: " + event.getStatus() +
                            ". Only DRAFT or REJECTED events can be edited."
            );
        }

        // Update fields
        if (title != null) event.setTitle(title);
        if (description != null) event.setDescription(description);
        if (eventDateTime != null) event.setEventDateTime(eventDateTime);
        if (registrationDeadline != null) event.setRegistrationDeadline(registrationDeadline);
        if (tags != null) event.setTags(tags);

        // Update venue/custom location
        if (venueId != null) {
            Venue venue = venueRepository.findById(venueId)
                    .orElseThrow(() -> new RuntimeException("Venue not found"));
            event.setVenue(venue);
            event.setCustomLocation(null);
        } else if (customLocation != null && !customLocation.isEmpty()) {
            event.setCustomLocation(customLocation);
            event.setVenue(null);
        }

        // Update capacity
        if (capacity != null) {
            event.setCapacity(capacity);
        }

        // Update categories
        if (primaryCategoryId != null) {
            EventCategory primaryCategory = categoryRepository.findById(primaryCategoryId)
                    .orElseThrow(() -> new RuntimeException("Primary category not found"));
            event.setPrimaryCategory(primaryCategory);
        }

        if (secondaryCategoryId != null) {
            EventCategory secondaryCategory = categoryRepository.findById(secondaryCategoryId)
                    .orElseThrow(() -> new RuntimeException("Secondary category not found"));
            event.setSecondaryCategory(secondaryCategory);
        }

        if (tertiaryCategoryId != null) {
            EventCategory tertiaryCategory = categoryRepository.findById(tertiaryCategoryId)
                    .orElseThrow(() -> new RuntimeException("Tertiary category not found"));
            event.setTertiaryCategory(tertiaryCategory);
        }

        event.setUpdatedAt(LocalDateTime.now());
        Event updated = eventRepository.save(event);

        System.out.println("✅ Event updated: " + event.getTitle());
        return updated;
    }

    // ==========================================
    // SUBMIT FOR APPROVAL
    // ==========================================

    /**
     * Submit event for approval (DRAFT → PENDING).
     */
    @Transactional
    public Event submitForApproval(Long eventId) {
        Event event = getEventById(eventId);

        if (!event.canBeSubmitted()) {
            throw new RuntimeException(
                    "Cannot submit event in status: " + event.getStatus() +
                            ". Only DRAFT events can be submitted."
            );
        }

        event.setStatus(EventStatus.PENDING);
        event.setUpdatedAt(LocalDateTime.now());

        Event submitted = eventRepository.save(event);

        System.out.println("✅ Event submitted for approval: " + event.getTitle());
        return submitted;
    }

    // ==========================================
    // APPROVE EVENT
    // ==========================================

    /**
     * Approve event (PENDING → APPROVED).
     * In Phase 3A, any FACULTY_AUTHORITY can approve.
     */
    @Transactional
    public Event approveEvent(Long eventId, Long approverId) {
        Event event = getEventById(eventId);

        if (!event.canBeApproved()) {
            throw new RuntimeException(
                    "Cannot approve event in status: " + event.getStatus() +
                            ". Only PENDING events can be approved."
            );
        }

        User approver = userRepository.findById(approverId)
                .orElseThrow(() -> new RuntimeException("Approver not found"));

        // Validate approver has permission (Phase 3A: just check role)
        if (approver.getRole() != UserRole.FACULTY_AUTHORITY &&
                approver.getRole() != UserRole.SYSTEM_ADMIN) {
            throw new RuntimeException("Only FACULTY_AUTHORITY or SYSTEM_ADMIN can approve events");
        }

        event.setStatus(EventStatus.APPROVED);
        event.setApprovedBy(approver);
        event.setApprovedAt(LocalDateTime.now());
        event.setUpdatedAt(LocalDateTime.now());

        Event approved = eventRepository.save(event);

        System.out.println("✅ Event approved: " + event.getTitle() + " by " + approver.getEmail());
        return approved;
    }

    // ==========================================
    // REJECT EVENT
    // ==========================================

    /**
     * Reject event (PENDING → REJECTED).
     */
    @Transactional
    public Event rejectEvent(Long eventId, Long approverId, String reason) {
        Event event = getEventById(eventId);

        if (!event.canBeApproved()) {
            throw new RuntimeException(
                    "Cannot reject event in status: " + event.getStatus() +
                            ". Only PENDING events can be rejected."
            );
        }

        User approver = userRepository.findById(approverId)
                .orElseThrow(() -> new RuntimeException("Approver not found"));

        // Validate approver has permission
        if (approver.getRole() != UserRole.FACULTY_AUTHORITY &&
                approver.getRole() != UserRole.SYSTEM_ADMIN) {
            throw new RuntimeException("Only FACULTY_AUTHORITY or SYSTEM_ADMIN can reject events");
        }

        event.setStatus(EventStatus.REJECTED);
        event.setRejectionReason(reason);
        event.setUpdatedAt(LocalDateTime.now());

        Event rejected = eventRepository.save(event);

        System.out.println("✅ Event rejected: " + event.getTitle() + " by " + approver.getEmail());
        return rejected;
    }

    // ==========================================
    // PUBLISH EVENT
    // ==========================================

    /**
     * Publish event (APPROVED → PUBLISHED).
     * Makes event visible to students.
     */
    @Transactional
    public Event publishEvent(Long eventId) {
        Event event = getEventById(eventId);

        if (!event.canBePublished()) {
            throw new RuntimeException(
                    "Cannot publish event in status: " + event.getStatus() +
                            ". Only APPROVED events can be published."
            );
        }

        event.setStatus(EventStatus.PUBLISHED);
        event.setUpdatedAt(LocalDateTime.now());

        Event published = eventRepository.save(event);

        System.out.println("✅ Event published: " + event.getTitle());
        return published;
    }

    // ==========================================
    // QUERY METHODS
    // ==========================================

    /**
     * Get event by ID.
     */
    public Event getEventById(Long id) {
        return eventRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Event not found with ID: " + id));
    }

    /**
     * Get all events (paginated).
     */
    public Page<Event> getAllEvents(Pageable pageable) {
        return eventRepository.findAll(pageable);
    }

    /**
     * Get events by status (paginated).
     */
    public Page<Event> getEventsByStatus(EventStatus status, Pageable pageable) {
        return eventRepository.findByStatus(status, pageable);
    }

    /**
     * Get published events (for students to browse).
     */
    public Page<Event> getPublishedEvents(Pageable pageable) {
        return eventRepository.findByStatusOrderByEventDateTimeDesc(EventStatus.PUBLISHED, pageable);
    }

    /**
     * Get events created by a user.
     */
    public Page<Event> getEventsByCreator(Long userId, Pageable pageable) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return eventRepository.findByCreatedBy(user, pageable);
    }

    /**
     * Get upcoming published events.
     */
    public List<Event> getUpcomingPublishedEvents() {
        return eventRepository.findUpcomingPublishedEvents(LocalDateTime.now());
    }
}