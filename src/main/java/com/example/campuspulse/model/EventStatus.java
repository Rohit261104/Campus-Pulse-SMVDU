package com.example.campuspulse.model;

/**
 * Event lifecycle status.
 */
public enum EventStatus {
    DRAFT,       // Coordinator is editing
    PENDING,     // Submitted for approval
    APPROVED,    // Approved, ready to publish
    PUBLISHED,   // Live, students can see
    REJECTED,    // Approval rejected
    CANCELLED,   // Event cancelled
    COMPLETED    // Event happened, archived
}