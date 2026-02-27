package com.example.campuspulse.model;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDateTime;

/**
 * Event entity: Tech workshops, sports events, cultural programs, etc.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@Entity
@Table(name = "events", indexes = {
        @Index(name = "idx_event_date", columnList = "event_date_time"),
        @Index(name = "idx_event_status", columnList = "status"),
        @Index(name = "idx_event_category", columnList = "category_id"),
        @Index(name = "idx_status_date", columnList = "status, event_date_time")
})
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false, length = 2000)
    private String description;

    @Column(name = "event_date_time", nullable = false)
    private LocalDateTime eventDateTime;

    // ==========================================
    // VENUE: Either predefined OR custom location
    // ==========================================

    @ManyToOne
    @JoinColumn(name = "venue_id")
    private Venue venue;  // Predefined venue from dropdown

    @Column(name = "custom_location", length = 200)
    private String customLocation;  // Free text: "Outside CSE", "Online"

    // At least one must be set: venue OR customLocation

    // ==========================================
    // CAPACITY & REGISTRATION
    // ==========================================

    @Column(nullable = false)
    private Integer capacity;  // Max attendees (from venue or custom)

    @Column(nullable = false)
    private Integer registeredCount = 0;

    @Column(nullable = false)
    private Integer waitlistCount = 0;

    private LocalDateTime registrationDeadline;

    // ==========================================
    // CATEGORIZATION
    // ==========================================

    @ManyToOne
    @JoinColumn(name = "category_id", nullable = false)
    private EventCategory category;

    @Column(length = 500)
    private String tags;  // Comma-separated: "workshop,ai,ml"

    // ==========================================
    // STATUS & APPROVAL
    // ==========================================

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EventStatus status = EventStatus.DRAFT;

    @ManyToOne
    @JoinColumn(name = "approved_by")
    private User approvedBy;

    private LocalDateTime approvedAt;

    @Column(length = 500)
    private String rejectionReason;  // If status = REJECTED

    // ==========================================
    // METADATA
    // ==========================================

    @Column(length = 500)
    private String imageUrl;  // Event poster/banner

    @ManyToOne
    @JoinColumn(name = "created_by", nullable = false)
    private User createdBy;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @Version
    private Long version;  // Optimistic locking

    // ==========================================
    // CONSTRUCTORS
    // ==========================================

    public Event() {
        this.createdAt = LocalDateTime.now();
        this.status = EventStatus.DRAFT;
        this.registeredCount = 0;
        this.waitlistCount = 0;
    }

    // ==========================================
    // HELPER METHODS
    // ==========================================

    public boolean hasVenue() {
        return venue != null;
    }

    public boolean hasCustomLocation() {
        return customLocation != null && !customLocation.isEmpty();
    }

    public String getLocationDisplay() {
        if (venue != null) {
            return venue.getName();
        }
        if (customLocation != null) {
            return customLocation;
        }
        return "TBD";
    }

    public boolean isFull() {
        return registeredCount >= capacity;
    }

    public boolean isRegistrationOpen() {
        if (status != EventStatus.PUBLISHED) {
            return false;
        }
        if (registrationDeadline != null && LocalDateTime.now().isAfter(registrationDeadline)) {
            return false;
        }
        return true;
    }

    public boolean canBeEdited() {
        return status == EventStatus.DRAFT || status == EventStatus.REJECTED;
    }

    public boolean canBeSubmitted() {
        return status == EventStatus.DRAFT;
    }

    public boolean canBeApproved() {
        return status == EventStatus.PENDING;
    }

    public boolean canBePublished() {
        return status == EventStatus.APPROVED;
    }

    // ==========================================
    // GETTERS AND SETTERS
    // ==========================================

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDateTime getEventDateTime() { return eventDateTime; }
    public void setEventDateTime(LocalDateTime eventDateTime) { this.eventDateTime = eventDateTime; }

    public Venue getVenue() { return venue; }
    public void setVenue(Venue venue) { this.venue = venue; }

    public String getCustomLocation() { return customLocation; }
    public void setCustomLocation(String customLocation) { this.customLocation = customLocation; }

    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }

    public Integer getRegisteredCount() { return registeredCount; }
    public void setRegisteredCount(Integer registeredCount) { this.registeredCount = registeredCount; }

    public Integer getWaitlistCount() { return waitlistCount; }
    public void setWaitlistCount(Integer waitlistCount) { this.waitlistCount = waitlistCount; }

    public LocalDateTime getRegistrationDeadline() { return registrationDeadline; }
    public void setRegistrationDeadline(LocalDateTime registrationDeadline) {
        this.registrationDeadline = registrationDeadline;
    }

    public EventCategory getCategory() { return category; }
    public void setCategory(EventCategory category) { this.category = category; }

    public String getTags() { return tags; }
    public void setTags(String tags) { this.tags = tags; }

    public EventStatus getStatus() { return status; }
    public void setStatus(EventStatus status) { this.status = status; }

    public User getApprovedBy() { return approvedBy; }
    public void setApprovedBy(User approvedBy) { this.approvedBy = approvedBy; }

    public LocalDateTime getApprovedAt() { return approvedAt; }
    public void setApprovedAt(LocalDateTime approvedAt) { this.approvedAt = approvedAt; }

    public String getRejectionReason() { return rejectionReason; }
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public User getCreatedBy() { return createdBy; }
    public void setCreatedBy(User createdBy) { this.createdBy = createdBy; }

    public LocalDateTime getCreatedAt() { return createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public Long getVersion() { return version; }
}