package com.example.campuspulse.model;

/**
 * Type of venue for approval logic.
 */
public enum VenueType {
    MANAGED,     // Needs approval, capacity tracked (Matrika, Seminar Halls)
    OPEN_SPACE   // No approval, no capacity limit (Red Rocks, BC Junction)
}