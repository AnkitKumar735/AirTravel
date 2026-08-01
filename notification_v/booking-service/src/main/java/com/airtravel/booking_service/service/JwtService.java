package com.airtravel.booking_service.service;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;
import javax.crypto.SecretKey;
import java.util.Date;
import java.util.List;
import java.util.function.Function;

/**
 * JWT Service for Booking Service
 * Handles JWT token validation and extraction
 */
@Service
public class JwtService {

    // Same secret key as auth service for consistency
    private static final String SECRET_KEY = "airtravel-secret-key-for-jwt-token-generation-2024-secure-key";

    /**
     * Extract email from JWT token
     */
    public String extractEmail(String token) {
        // Try standard subject, then fallback keys some auth services may use
        String email = extractClaim(token, Claims::getSubject);
        if (email == null) {
            email = extractClaim(token, c -> (String) c.get("email"));
        }
        return email;
    }

    /**
     * Extract user ID from JWT token (supports multiple possible claim keys for resilience)
     */
    public Long extractUserId(String token) {
        Long id = extractClaim(token, claims -> claims.get("userId", Long.class));
        if (id == null) {
            // Common alternative keys
            Object alt = extractClaim(token, c -> c.get("id"));
            if (alt == null) alt = extractClaim(token, c -> c.get("user_id"));
            if (alt == null) alt = extractClaim(token, c -> c.get("uid"));
            if (alt == null) alt = extractClaim(token, c -> c.get("sub")); // sometimes numeric subject
            if (alt instanceof Number) {
                id = ((Number) alt).longValue();
            } else if (alt instanceof String) {
                try { id = Long.parseLong((String) alt); } catch (NumberFormatException ignored) {}
            }
        }
        return id;
    }

    /**
     * Extract role from JWT token with fallbacks.
     */
    public String extractRole(String token) {
        String role = extractClaim(token, claims -> claims.get("role", String.class));
        if (role == null) {
            // Some tokens might store roles as an array/list under "roles" or "authorities"
            Object alt = extractClaim(token, c -> c.get("roles"));
            if (alt == null) alt = extractClaim(token, c -> c.get("authorities"));
            if (alt instanceof List<?> list && !list.isEmpty()) {
                Object first = list.get(0);
                if (first != null) role = first.toString();
            } else if (alt instanceof String s) {
                // Could be comma separated
                role = s.contains(",") ? s.split(",")[0].trim() : s.trim();
            }
        }
        if (role != null && role.startsWith("ROLE_")) {
            role = role.substring(5); // normalize without prefix; filter will prepend
        }
        return role;
    }

    /**
     * Extract permissions from JWT token
     */
    @SuppressWarnings("unchecked")
    public List<String> extractPermissions(String token) {
        return extractClaim(token, claims -> (List<String>) claims.get("permissions"));
    }

    /**
     * Extract expiration date from JWT token
     */
    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    /**
     * Extract specific claim from JWT token
     */
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        try {
            final Claims claims = extractAllClaims(token);
            return claimsResolver.apply(claims);
        } catch (Exception e) {
            // Swallow to allow fallback attempts; detailed debug can be enabled if needed
            return null;
        }
    }

    /**
     * Extract all claims from JWT token
     */
    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * Check if token is expired
     */
    public Boolean isTokenExpired(String token) {
        Date exp = extractExpiration(token);
        return exp != null && exp.before(new Date());
    }

    /**
     * Validate JWT token
     */
    public Boolean validateToken(String token, String email) {
        final String extractedEmail = extractEmail(token);
        return (extractedEmail != null && extractedEmail.equals(email) && !isTokenExpired(token));
    }

    /**
     * Validate JWT token
     */
    public Boolean validateToken(String token) {
        try {
            Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    /**
     * Get signing key for JWT
     */
    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(SECRET_KEY.getBytes());
    }
}
