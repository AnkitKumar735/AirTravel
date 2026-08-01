package com.airtravel.flight_service.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.crypto.SecretKey;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * JWT Authentication Filter for Flight Service
 * Validates JWT tokens sent from API Gateway and sets security context
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String SECRET_KEY = "airtravel-secret-key-for-jwt-token-generation-2024-secure-key";

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        final String authorizationHeader = request.getHeader("Authorization");
        final String userEmail = request.getHeader("X-User-Email");
        final String userRole = request.getHeader("X-User-Role");
        final String userId = request.getHeader("X-User-Id");

        String jwt = null;
        String email = null;
        String role = null;
        Long extractedUserId = null;

        // Extract JWT from Authorization header
        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            jwt = authorizationHeader.substring(7);
            try {
                email = extractEmail(jwt);
                role = extractRole(jwt);
                extractedUserId = extractUserId(jwt);
            } catch (Exception e) {
                System.err.println("Error extracting data from JWT: " + e.getMessage());
            }
        }

        // Use gateway headers if JWT extraction fails or as fallback
        if (email == null && userEmail != null) {
            email = userEmail;
        }
        if (role == null && userRole != null) {
            role = userRole;
        }
        if (extractedUserId == null && userId != null) {
            try {
                extractedUserId = Long.parseLong(userId);
            } catch (NumberFormatException e) {
                System.err.println("Error parsing user ID from header: " + e.getMessage());
            }
        }

        // Set authentication if user is valid and not already authenticated
        if (email != null && role != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            try {
                // Validate token if present
                if (jwt != null) {
                    if (!validateToken(jwt, email)) {
                        filterChain.doFilter(request, response);
                        return;
                    }
                }

                // Create authentication with role
                List<SimpleGrantedAuthority> authorities = new ArrayList<>();
                authorities.add(new SimpleGrantedAuthority("ROLE_" + role.toUpperCase()));

                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(email, null, authorities);
                SecurityContextHolder.getContext().setAuthentication(authToken);

                // Add user info to request attributes for controllers
                request.setAttribute("userEmail", email);
                request.setAttribute("userRole", role);
                if (extractedUserId != null) {
                    request.setAttribute("userId", extractedUserId);
                }
            } catch (Exception e) {
                System.err.println("Error setting up authentication: " + e.getMessage());
            }
        }

        filterChain.doFilter(request, response);
    }

    /**
     * Extract email from JWT token
     */
    private String extractEmail(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    /**
     * Extract role from JWT token
     */
    private String extractRole(String token) {
        return extractClaim(token, claims -> claims.get("role", String.class));
    }

    /**
     * Extract user ID from JWT token
     */
    private Long extractUserId(String token) {
        return extractClaim(token, claims -> claims.get("userId", Long.class));
    }

    /**
     * Generic method to extract claims
     */
    private <T> T extractClaim(String token, java.util.function.Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    /**
     * Extract all claims from token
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
    private Boolean isTokenExpired(String token) {
        return extractClaim(token, Claims::getExpiration).before(new java.util.Date());
    }

    /**
     * Validate token against user email
     */
    private Boolean validateToken(String token, String email) {
        final String tokenEmail = extractEmail(token);
        return (tokenEmail.equals(email) && !isTokenExpired(token));
    }

    /**
     * Get signing key for JWT
     */
    private SecretKey getSigningKey() {
        // Use the exact same secret key as the auth service
        byte[] keyBytes = SECRET_KEY.getBytes();
        // Ensure the key is at least 256 bits (32 bytes) for HS256
        if (keyBytes.length < 32) {
            byte[] expandedKey = new byte[32];
            System.arraycopy(keyBytes, 0, expandedKey, 0, Math.min(keyBytes.length, 32));
            keyBytes = expandedKey;
        }
        return Keys.hmacShaKeyFor(keyBytes);
    }
}