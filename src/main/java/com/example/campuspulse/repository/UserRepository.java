package com.example.campuspulse.repository;

import com.example.campuspulse.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * This interface handles ALL database operations for Users.
 * You don't write SQL! Spring generates it automatically.
 *
 * JpaRepository<User, Long> means:
 * - Works with User entity
 * - Primary key is Long type
 *
 * Spring auto-implements these methods:
 * - save(user) → INSERT or UPDATE
 * - findById(id) → SELECT WHERE id = ?
 * - findAll() → SELECT * FROM users
 * - deleteById(id) → DELETE WHERE id = ?
 * - count() → SELECT COUNT(*)
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Find a user by their email address.
     *
     * Spring automatically generates SQL:
     * SELECT * FROM users WHERE email = ?
     *
     * Optional means: might return a user, might return empty
     * (safer than null)
     */
    Optional<User> findByEmail(String email);

    /**
     * Check if a user exists with this email.
     *
     * Spring generates:
     * SELECT EXISTS(SELECT 1 FROM users WHERE email = ?)
     *
     * Returns: true or false
     */
    boolean existsByEmail(String email);
}