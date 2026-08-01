package com.airtravel.booking_service.config;

import com.airtravel.booking_service.service.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * JWT Authentication Filter for Booking Service
 * Validates JWT tokens and sets up security context
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtService jwtService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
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
                email = jwtService.extractEmail(jwt);
                role = jwtService.extractRole(jwt);
                extractedUserId = jwtService.extractUserId(jwt);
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

        // Set up security context if we have valid authentication data
        if (email != null && role != null && extractedUserId != null &&
            SecurityContextHolder.getContext().getAuthentication() == null) {

            // Validate token if present
            if (jwt != null) {
                if (!jwtService.validateToken(jwt)) {
                    filterChain.doFilter(request, response);
                    return;
                }
            }

            // Store JWT token in request for service-to-service calls
            if (jwt != null) {
                request.setAttribute("JWT_TOKEN", jwt);
            }

            // Create authorities based on role
            List<SimpleGrantedAuthority> authorities = new ArrayList<>();
            authorities.add(new SimpleGrantedAuthority("ROLE_" + role.toUpperCase()));

            // Create custom authentication token that includes user ID
            UserAuthenticationToken authToken = new UserAuthenticationToken(
                email, null, authorities, extractedUserId, role);

            SecurityContextHolder.getContext().setAuthentication(authToken);
        }

        filterChain.doFilter(request, response);
    }

    /**
     * Custom authentication token that includes user ID and role
     */
    public static class UserAuthenticationToken extends UsernamePasswordAuthenticationToken {
        private final Long userId;
        private final String role;

        public UserAuthenticationToken(Object principal, Object credentials,
                                     List<SimpleGrantedAuthority> authorities,
                                     Long userId, String role) {
            super(principal, credentials, authorities);
            this.userId = userId;
            this.role = role;
        }

        public Long getUserId() {
            return userId;
        }

        public String getRole() {
            return role;
        }
    }
}
