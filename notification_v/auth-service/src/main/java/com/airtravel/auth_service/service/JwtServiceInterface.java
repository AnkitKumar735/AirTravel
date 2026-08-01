package com.airtravel.auth_service.service;

import io.jsonwebtoken.Claims;
import java.util.Date;
import java.util.List;

/**
 * JWT Service Interface for Epic 1 - Authentication
 * Defines contract for JWT token operations
 */
public interface JwtServiceInterface {

    /**
     * Generate JWT token for authenticated user
     */
    String generateToken(String email, String role, Long userId, List<String> permissions);

    /**
     * Generate refresh token
     */
    String generateRefreshToken(String email);

    /**
     * Extract email from token
     */
    String extractEmail(String token);

    /**
     * Extract role from token
     */
    String extractRole(String token);

    /**
     * Extract user ID from token
     */
    Long extractUserId(String token);

    /**
     * Extract permissions from token
     */
    List<String> extractPermissions(String token);

    /**
     * Extract expiration date from token
     */
    Date extractExpiration(String token);

    /**
     * Generic method to extract claims
     */
    <T> T extractClaim(String token, java.util.function.Function<Claims, T> claimsResolver);

    /**
     * Check if token is expired
     */
    Boolean isTokenExpired(String token);

    /**
     * Validate token against user email
     */
    Boolean validateToken(String token, String email);

    /**
     * Validate token format and signature
     */
    Boolean isValidToken(String token);

    /**
     * Get token expiration time in milliseconds
     */
    long getExpirationTime();

    /**
     * Generate permissions based on role
     */
    List<String> generatePermissions(String role);
}
