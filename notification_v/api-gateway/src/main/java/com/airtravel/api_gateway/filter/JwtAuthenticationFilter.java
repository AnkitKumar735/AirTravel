package com.airtravel.api_gateway.filter;

import com.airtravel.api_gateway.service.JwtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * Global JWT Authentication Filter for API Gateway
 * Validates JWT tokens for all incoming requests before routing to microservices
 */
@Component
public class JwtAuthenticationFilter implements GlobalFilter, Ordered {

    private static final String PATH_HEALTH = "/health";


    private final JwtService jwtService;

    @Autowired
    public JwtAuthenticationFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();

        // Allow public endpoints without authentication
        if (isPublicEndpoint(path)) {
            return chain.filter(exchange);
        }

        // Extract JWT token from Authorization header
        String authHeader = request.getHeaders().getFirst("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return handleUnauthorized(exchange, "Missing or invalid Authorization header");
        }

        String token = authHeader.substring(7);

        try {
            // Validate JWT token
            if (Boolean.FALSE.equals(jwtService.isValidToken(token)) || Boolean.TRUE.equals(jwtService.isTokenExpired(token))) {
                return handleUnauthorized(exchange, "Invalid or expired JWT token");
            }

            // Extract user information from token
            String email = jwtService.extractEmail(token);
            String role = jwtService.extractRole(token);
            Long userId = jwtService.extractUserId(token);

            // Check role-based access for specific endpoints
            if (!hasRequiredRole(path, role)) {
                return handleForbidden(exchange, "Insufficient permissions for this endpoint");
            }

            // Add user information to request headers for downstream services
            ServerHttpRequest modifiedRequest = request.mutate()
                    .header("X-User-Email", email)
                    .header("X-User-Role", role)
                    .header("X-User-Id", String.valueOf(userId))
                    .build();

            return chain.filter(exchange.mutate().request(modifiedRequest).build());

        } catch (Exception e) {
            return handleUnauthorized(exchange, "JWT token validation failed: " + e.getMessage());
        }
    }

    /**
     * Check if the endpoint is public and doesn't require authentication
     */
    private boolean isPublicEndpoint(String path) {
        // Actuator endpoints
        if (path.startsWith("/actuator")) return true;

        // Auth service public endpoints
        if (path.startsWith("/api/auth/login")) return true;
        if (path.startsWith("/api/auth/register")) return true;
        if (path.startsWith("/api/auth/health")) return true;

        // Flight service public endpoints
        if (path.startsWith("/api/flights/search")) return true;
        if (path.startsWith("/api/flights/destinations")) return true;
        if (path.startsWith("/api/flights/origins")) return true;
        if (path.startsWith("/api/flights/health")) return true;

        // Passenger flight search endpoints - PUBLIC ACCESS (Epic 4.1)
        if (path.startsWith("/api/passenger/flights/")) return true;

        // Other service health endpoints
        if (path.startsWith("/api/crew/health")) return true;
        if (path.startsWith("/api/aircraft/health")) return true;
        if (path.startsWith("/api/routes/health")) return true;
        if (path.startsWith("/api/bookings/health")) return true;

        // Documentation endpoints
        if (path.contains("swagger")) return true;
        if (path.contains("api-docs")) return true;

        return false;
    }

    /**
     * Check if user has required role for the endpoint
     */
    private boolean hasRequiredRole(String path, String userRole) {
        // Admin-only endpoints
        if (isAdminOnlyEndpoint(path)) {
            return "ADMIN".equals(userRole);
        }

        // Passenger endpoints (both ADMIN and PASSENGER can access)
        if (isPassengerEndpoint(path)) {
            return "ADMIN".equals(userRole) || "PASSENGER".equals(userRole);
        }

        // Default: allow if authenticated
        return true;
    }

    /**
     * Check if endpoint requires admin role
     */
    private boolean isAdminOnlyEndpoint(String path) {
        // Admin-only user management endpoints
        if (path.startsWith("/api/auth/users") || path.startsWith("/api/auth/statistics")) {
            return true;
        }

        // Aircraft management - ALL operations are admin only (except health)
        if (path.startsWith("/api/aircraft") && !path.endsWith(PATH_HEALTH)) {
            return true;
        }

        // Flight management - Only CUD operations are admin only
        if (path.startsWith("/api/flights")) {
            // Allow these read operations for authenticated users
            if (path.contains("/search") || path.contains("/destinations") ||
                path.contains("/origins") || path.endsWith(PATH_HEALTH)) {
                return false;
            }
            // Allow simple GET requests (read operations)
            if (path.matches("/api/flights") || path.matches("/api/flights/\\d+")) {
                return false;
            }
            return true; // All other operations are admin only
        }

        // Crew management - CUD operations are admin only, read operations allowed
        if (path.startsWith("/api/crew")) {
            // Allow these read operations
            return !path.endsWith(PATH_HEALTH) && !path.contains("/available") &&
                    !path.contains("/position") && !path.contains("/stats") &&
                    !path.matches("/api/crew") && !path.matches("/api/crew/\\d+");// CUD operations are admin only
        }

        // Route management - CUD operations are admin only, read operations allowed
        if (path.startsWith("/api/routes")) {
            // Allow these read operations
            return !path.endsWith(PATH_HEALTH) && !path.contains("/search") &&
                    !path.contains("/origin") && !path.contains("/destination") &&
                    !path.contains("/origins") && !path.contains("/destinations") &&
                    !path.contains("/stats") && !path.matches("/api/routes") &&
                    !path.matches("/api/routes/\\d+");// CUD operations are admin only
        }

        return false;
    }

    /**
     * Check if endpoint is for passengers
     */
    private boolean isPassengerEndpoint(String path) {
        return path.startsWith("/api/bookings") || path.startsWith("/api/auth/profile");
    }

    /**
     * Handle unauthorized access (401)
     */
    private Mono<Void> handleUnauthorized(ServerWebExchange exchange, String message) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().add("Content-Type", "application/json");

        String body = String.format("{\"error\":\"Unauthorized\",\"message\":\"%s\",\"timestamp\":\"%s\"}",
                                  message, java.time.Instant.now());

        org.springframework.core.io.buffer.DataBuffer buffer = response.bufferFactory().wrap(body.getBytes());
        return response.writeWith(Mono.just(buffer));
    }

    /**
     * Handle forbidden access (403)
     */
    private Mono<Void> handleForbidden(ServerWebExchange exchange, String message) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.FORBIDDEN);
        response.getHeaders().add("Content-Type", "application/json");

        String body = String.format("{\"error\":\"Forbidden\",\"message\":\"%s\",\"timestamp\":\"%s\"}",
                                  message, java.time.Instant.now());

        org.springframework.core.io.buffer.DataBuffer buffer = response.bufferFactory().wrap(body.getBytes());
        return response.writeWith(Mono.just(buffer));
    }

    @Override
    public int getOrder() {
        return -1; // Execute this filter first
    }
}
