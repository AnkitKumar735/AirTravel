package com.airtravel.auth_service.repository;

import com.airtravel.auth_service.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

/**
 * User repository for Epic 1 - Authentication and User Management
 * Supports JWT authentication for Admin and Passenger roles
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Find user by email for authentication
     */
    Optional<User> findByEmail(String email);

    /**
     * Check if email already exists for registration validation
     */
    boolean existsByEmail(String email);

    /**
     * Find users by role for admin management
     */
    List<User> findByRole(User.Role role);

    /**
     * Find active users by role
     */
    @Query("SELECT u FROM User u WHERE u.role = :role AND u.status = 'ACTIVE'")
    List<User> findActiveUsersByRole(@Param("role") User.Role role);

    /**
     * Find users by status
     */
    List<User> findByStatus(User.Status status);

    /**
     * Count users by role for statistics
     */
    long countByRole(User.Role role);

    /**
     * Count users by status - Required for getUserStatistics()
     */
    long countByStatus(User.Status status);

    /**
     * Find users by name pattern for search
     */
    @Query("SELECT u FROM User u WHERE LOWER(CONCAT(u.firstName, ' ', u.lastName)) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<User> findByNameContaining(@Param("name") String name);
}
