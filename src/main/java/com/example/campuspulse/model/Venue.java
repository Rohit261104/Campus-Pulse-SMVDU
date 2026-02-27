package com.example.campuspulse.model;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDateTime;

/**
 * Venue entity: Matrika, Red Rocks, Seminar Halls, etc.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@Entity
@Table(name = "venues")
public class Venue {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;  // "Matrika Auditorium", "Red Rocks"

    @Column(length = 200)
    private String location;  // "Main Academic Block", "Near Canteen"

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private VenueType type;  // MANAGED or OPEN_SPACE

    private Integer capacity;  // NULL for open spaces (not tracked)

    // Only for MANAGED venues that belong to a school
    @ManyToOne
    @JoinColumn(name = "school_id")
    private School school;  // NULL = central venue (Matrika, LTs)

    // Who approves this venue? (only matters for MANAGED venues)
    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private VenueApprovalAuthority approvalAuthority;

    @Column(nullable = false)
    private Boolean enabled = true;  // Can be disabled for maintenance

    @Column(length = 500)
    private String amenities;  // "Projector, AC, Sound System"

    @Column(nullable = false)
    private LocalDateTime createdAt;

    // ==========================================
    // CONSTRUCTORS
    // ==========================================

    public Venue() {
        this.createdAt = LocalDateTime.now();
        this.enabled = true;
    }

    public Venue(String name, VenueType type, Integer capacity) {
        this();
        this.name = name;
        this.type = type;
        this.capacity = capacity;
    }

    // ==========================================
    // HELPER METHODS
    // ==========================================

    public boolean needsApproval() {
        return type == VenueType.MANAGED;
    }

    public boolean isCentralVenue() {
        return school == null && type == VenueType.MANAGED;
    }

    // ==========================================
    // GETTERS AND SETTERS
    // ==========================================

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public VenueType getType() { return type; }
    public void setType(VenueType type) { this.type = type; }

    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }

    public School getSchool() { return school; }
    public void setSchool(School school) { this.school = school; }

    public VenueApprovalAuthority getApprovalAuthority() { return approvalAuthority; }
    public void setApprovalAuthority(VenueApprovalAuthority approvalAuthority) {
        this.approvalAuthority = approvalAuthority;
    }

    public Boolean getEnabled() { return enabled; }
    public void setEnabled(Boolean enabled) { this.enabled = enabled; }

    public String getAmenities() { return amenities; }
    public void setAmenities(String amenities) { this.amenities = amenities; }

    public LocalDateTime getCreatedAt() { return createdAt; }
}