package com.careerhub.application.model;

/**
 * Application Status Enum
 * 
 * SYSTEM DESIGN NOTE:
 * Represents the Kanban board columns in the Application Tracker.
 * The lifecycle flows left-to-right:
 * 
 *   WISHLIST → APPLIED → ASSESSMENT → INTERVIEW → OFFER
 *                                               → REJECTED
 *   (Any state) → WITHDRAWN
 * 
 * Users can move applications between any states (no strict enforcement)
 * because real-world application processes aren't always linear.
 */
public enum ApplicationStatus {
    WISHLIST,
    APPLIED,
    ASSESSMENT,
    INTERVIEW,
    OFFER,
    REJECTED,
    WITHDRAWN
}
