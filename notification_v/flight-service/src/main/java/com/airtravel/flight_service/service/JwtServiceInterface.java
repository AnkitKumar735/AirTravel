package com.airtravel.flight_service.service;

import io.jsonwebtoken.Claims;

import java.util.Date;
import java.util.List;

/**
 * JWT Service Interface for Flight Service - validates tokens from Auth Service
 * Defines contract for JWT token validation operations
 */
public interface JwtServiceInterface {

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
     * Validate token format and signature
     */
    Boolean isValidToken(String token);
}
