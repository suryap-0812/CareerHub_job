package com.careerhub.user.model;

/**
 * User roles enum.
 * Maps to PostgreSQL enum type 'user_role'.
 * 
 * SYSTEM DESIGN NOTE:
 * Only two roles for V1:
 * - USER: regular users (students, graduates)
 * - ADMIN: platform administrators (manage scrapers, users, sources)
 * 
 * We use Java enum + @Enumerated(STRING) so Hibernate stores
 * "USER" or "ADMIN" in the database (not integer ordinals which
 * break if you reorder the enum).
 */
public enum Role {
    USER,
    ADMIN
}
