package com.example.campuspulse.model;

/**
 * Who can approve venue usage.
 * (Used in Phase 3B for dual approval)
 */
public enum VenueApprovalAuthority {
    SCHOOL,             // School's faculty/HOD approves
    CENTRAL_ADMIN,      // Central authority (Siddhu sir) approves
    SPORTS_COORDINATOR  // Sports coordinator approves
}