package com.example.campuspulse.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonIgnore;


// Add this annotation just above @Entity
@JsonInclude(JsonInclude.Include.NON_NULL)
/**
 * This class represents a USER in our database.
 * Think of it as a blueprint for the "users" table.
 *
 * @Entity tells Spring: "This is a database table"
 * @Table specifies the table name
 */

@Entity
@Table(name = "users")
public class User {

    // PRIMARY KEY - unique identifier for each user
    @Id  // This is the primary key
    @GeneratedValue(strategy = GenerationType.IDENTITY)  // Auto-increment
    private Long id;

    // EMAIL - must be unique, cannot be null
    @Column(nullable = false, unique = true)
    private String email;

    // PASSWORD - stored as hash, never plain text
    @JsonIgnore
    @Column(nullable = false)
    private String password;

    // ==========================================
    // FIXED: Use Enum instead of String
    // ==========================================

    /**
     * User role as enum.
     *
     * @Enumerated(EnumType.STRING) stores "STUDENT", "ADMIN" as strings
     * (not 0, 1, 2 which would break if you reorder the enum)
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private UserRole role;
//    // ROLE - what type of user is this?
//    @Column(nullable = false)
//    private String role;  // "STUDENT", "COORDINATOR", etc.

    // TIMESTAMPS - when was this user created?
    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private Boolean enabled = true;

    // ==========================================
    // NEW FIELDS FOR ADMIN MANAGEMENT
    // ==========================================

    /**
     * Must change password on next login?
     * Set to true for:
     * - Newly created accounts
     * - Password reset by admin
     */
    @Column(nullable = false)
    private Boolean mustChangePassword = true;

    /**
     * When was password last changed?
     */
    private LocalDateTime lastPasswordChange;

    /**
     * Soft delete: when was user deactivated?
     * NULL = active, NOT NULL = disabled
     */
    private LocalDateTime deletedAt;

    /**
     * Who created this user? (admin user ID)
     */
    @Column(name = "created_by")
    private Long createdBy;


    // ==========================================
    // NEW: STUDENT-SPECIFIC FIELDS
    // ==========================================

    /**
     * Entry number extracted from email.
     * Example: 23bcs060@smvdu.ac.in → entryNumber = "23bcs060"
     *
     * Only for STUDENT role, null for others.
     */
    private String entryNumber;

    /**
     * Year of admission extracted from email.
     * Example: 23bcs060 → admissionYear = 2023
     */
    private Integer admissionYear;

    /**
     * Which program is this student enrolled in?
     * Links to programs table.
     */
    @ManyToOne
    @JoinColumn(name = "program_id")
    private Program program;

//    /**
//     * Which department does this student belong to?
//     * Links to departments table.
//     */
//    @ManyToOne
//    @JoinColumn(name = "department_id")
//    private Department department;

    /**
     * Changed from Department to School
     */
    @ManyToOne
    @JoinColumn(name = "school_id")
    private School school;

    /**
     * Current year of study (computed).
     * Example: Admitted in 2023, now 2024 → currentYear = 2
     */
    private Integer currentYear;

    /**
     * Has this student graduated?
     * Computed based on program duration.
     */
    @Column(name = "alumni", nullable = false)
    private Boolean isAlumni = false;

    /**
     * For integrated programs: did student opt for early exit?
     * Example: 5-year Integrated → exit after 3 years
     */
    @Column(nullable = false)
    private Boolean optedEarlyExit = false;

    // ==========================================
    // CONSTRUCTORS
    // ==========================================

    // Empty constructor - required by JPA
    public User() {
        this.createdAt = LocalDateTime.now();
        this.enabled = true;
        this.isAlumni = false;
        this.optedEarlyExit = false;
        this.mustChangePassword = true;
    }

    // Constructor with fields
    public User(String email, String password, UserRole role) {
        this();
        this.email = email;
        this.password = password;
        this.role = role;
    }

    // ==========================================
    // HELPER METHODS
    // ==========================================

    /**
     * Check if user account is active (not soft deleted)
     */
    public boolean isActive() {
        return enabled && deletedAt == null;
    }

    /**
     * Soft delete this user
     */
    public void deactivate() {
        this.enabled = false;
        this.deletedAt = LocalDateTime.now();
    }

    /**
     * Reactivate soft deleted user
     */
    public void reactivate() {
        this.enabled = true;
        this.deletedAt = null;
    }

    // ==========================================
    // GETTERS AND SETTERS
    // (Every private field needs these)
    // ==========================================

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public UserRole getRole() {  // ← Changed return type
        return role;
    }

    public void setRole(UserRole role) {  // ← Changed parameter type
        this.role = role;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public Boolean getEnabled() {
        return enabled;
    }

    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }

    public Boolean getMustChangePassword() { return mustChangePassword; }
    public void setMustChangePassword(Boolean mustChangePassword) {
        this.mustChangePassword = mustChangePassword;
    }

    public LocalDateTime getLastPasswordChange() { return lastPasswordChange; }
    public void setLastPasswordChange(LocalDateTime lastPasswordChange) {
        this.lastPasswordChange = lastPasswordChange;
    }

    public LocalDateTime getDeletedAt() { return deletedAt; }
    public void setDeletedAt(LocalDateTime deletedAt) { this.deletedAt = deletedAt; }

    public Long getCreatedBy() { return createdBy; }
    public void setCreatedBy(Long createdBy) { this.createdBy = createdBy; }

    // NEW GETTERS/SETTERS

    public String getEntryNumber() {
        return entryNumber;
    }

    public void setEntryNumber(String entryNumber) {
        this.entryNumber = entryNumber;
    }

    public Integer getAdmissionYear() {
        return admissionYear;
    }

    public void setAdmissionYear(Integer admissionYear) {
        this.admissionYear = admissionYear;
    }

    public Program getProgram() {
        return program;
    }

    public void setProgram(Program program) {
        this.program = program;
    }

    public School getSchool() {
        return school;
    }

    public void setSchool(School school) {
        this.school = school;
    }

    public Integer getCurrentYear() {
        return currentYear;
    }

    public void setCurrentYear(Integer currentYear) {
        this.currentYear = currentYear;
    }

    public Boolean getIsAlumni() {
        return isAlumni;
    }

    public void setIsAlumni(Boolean isAlumni) {
        this.isAlumni = isAlumni;
    }

    public Boolean getOptedEarlyExit() {
        return optedEarlyExit;
    }

    public void setOptedEarlyExit(Boolean optedEarlyExit) {
        this.optedEarlyExit = optedEarlyExit;
    }
}

