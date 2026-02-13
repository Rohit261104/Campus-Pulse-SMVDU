package com.example.campuspulse.model;

/**
 * Enum for user roles.
 * Using enum prevents typos like "STUDNET" or "ADMIN" vs "ADMN"
 */
public enum UserRole {
    STUDENT,
    EVENT_COORDINATOR,
    FACULTY_AUTHORITY,
    SYSTEM_ADMIN
}