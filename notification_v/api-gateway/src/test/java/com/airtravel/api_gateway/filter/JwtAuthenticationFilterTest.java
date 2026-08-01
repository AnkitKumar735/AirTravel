package com.airtravel.api_gateway.filter;

import com.airtravel.api_gateway.service.JwtService;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.mockito.Mockito;
import reactor.core.publisher.Mono;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class JwtAuthenticationFilterTest {

    private JwtAuthenticationFilter filter;
    private SecretKey key;
    private static final String SECRET = "airtravel-secret-key-for-jwt-token-generation-2024-secure-key";

    @BeforeEach
    void setUp() {
        JwtService jwtService = new JwtService();
        filter = new JwtAuthenticationFilter(jwtService);
        key = Keys.hmacShaKeyFor(SECRET.getBytes());
    }

    private String createToken(String email, String role, long userId, long expiresInSeconds) {
        return Jwts.builder()
                .subject(email)
                .claim("role", role)
                .claim("userId", userId)
                .claim("permissions", List.of("READ"))
                .expiration(Date.from(Instant.now().plusSeconds(expiresInSeconds)))
                .signWith(key)
                .compact();
    }

    private MockServerWebExchange runFilter(String path, String authHeader, GatewayFilterChain chain) {
        MockServerHttpRequest.BaseBuilder<?> builder = MockServerHttpRequest.get(path);
        if (authHeader != null) builder.header("Authorization", authHeader);
        MockServerWebExchange exchange = MockServerWebExchange.from(builder.build());
        filter.filter(exchange, chain).block();
        return exchange;
    }

    @Test
    @DisplayName("Public endpoint bypasses auth")
    void testPublicEndpoint() {
        AtomicBoolean called = new AtomicBoolean(false);
        runFilter("/api/auth/login", null, ex -> { called.set(true); return Mono.empty(); });
        assertTrue(called.get());
    }

    @Test
    @DisplayName("Missing auth header returns 401")
    void testMissingHeader() {
        MockServerWebExchange ex = runFilter("/api/flights/manage", null, e -> Mono.empty());
        assertEquals(401, ex.getResponse().getStatusCode().value());
    }

    @Test
    @DisplayName("Non-Bearer auth header returns 401")
    void testNonBearerHeader() {
        MockServerWebExchange ex = runFilter("/api/flights/manage", "Basic abc123", e -> Mono.empty());
        assertEquals(401, ex.getResponse().getStatusCode().value());
    }

    @Test
    @DisplayName("Invalid token returns 401")
    void testInvalidToken() {
        MockServerWebExchange ex = runFilter("/api/flights/manage", "Bearer invalid", e -> Mono.empty());
        assertEquals(401, ex.getResponse().getStatusCode().value());
    }

    @Test
    @DisplayName("Expired token returns 401")
    void testExpiredToken() {
        String token = createToken("user@x.com", "PASSENGER", 5L, -60);
        MockServerWebExchange ex = runFilter("/api/flights/manage", "Bearer " + token, e -> Mono.empty());
        assertEquals(401, ex.getResponse().getStatusCode().value());
    }

    @Test
    @DisplayName("Passenger accessing admin endpoint gets 403")
    void testPassengerForbidden() {
        String token = createToken("user@x.com", "PASSENGER", 5L, 300);
        MockServerWebExchange ex = runFilter("/api/aircraft/create", "Bearer " + token, e -> Mono.empty());
        assertEquals(403, ex.getResponse().getStatusCode().value());
    }

    @Test
    @DisplayName("Passenger accessing passenger endpoint allowed and headers set")
    void testPassengerAllowed() {
        String token = createToken("user@x.com", "PASSENGER", 5L, 300);
        AtomicBoolean called = new AtomicBoolean(false);
        runFilter("/api/bookings/create", "Bearer " + token, ex -> {
            called.set(true);
            assertEquals("user@x.com", ex.getRequest().getHeaders().getFirst("X-User-Email"));
            assertEquals("PASSENGER", ex.getRequest().getHeaders().getFirst("X-User-Role"));
            assertEquals("5", ex.getRequest().getHeaders().getFirst("X-User-Id"));
            return Mono.empty();
        });
        assertTrue(called.get());
    }

    @Test
    @DisplayName("Admin accessing admin endpoint allowed")
    void testAdminAllowed() {
        String token = createToken("admin@x.com", "ADMIN", 1L, 300);
        AtomicBoolean called = new AtomicBoolean(false);
        runFilter("/api/aircraft/create", "Bearer " + token, ex -> { called.set(true); return Mono.empty(); });
        assertTrue(called.get());
    }

    @Test
    @DisplayName("Flight read endpoint allowed for passenger")
    void testFlightReadEndpointPassenger() {
        String token = createToken("user@x.com", "PASSENGER", 5L, 300);
        AtomicBoolean called = new AtomicBoolean(false);
        runFilter("/api/flights/123", "Bearer " + token, ex -> { called.set(true); return Mono.empty(); });
        assertTrue(called.get());
    }

    @Test
    @DisplayName("Crew update endpoint requires admin - passenger forbidden")
    void testCrewUpdateForbidden() {
        String token = createToken("user@x.com", "PASSENGER", 5L, 300);
        MockServerWebExchange ex = runFilter("/api/crew/update", "Bearer " + token, e -> Mono.empty());
        assertEquals(403, ex.getResponse().getStatusCode().value());
    }

    @Test
    @DisplayName("Exception thrown during claim extraction returns 401")
    void testExceptionDuringExtraction() {
        JwtService mockService = Mockito.mock(JwtService.class);
        when(mockService.isValidToken(anyString())).thenReturn(true);
        when(mockService.isTokenExpired(anyString())).thenReturn(false);
        when(mockService.extractEmail(anyString())).thenThrow(new RuntimeException("extract fail"));
        JwtAuthenticationFilter failingFilter = new JwtAuthenticationFilter(mockService);
        MockServerHttpRequest request = MockServerHttpRequest.get("/api/bookings/manage")
                .header("Authorization", "Bearer sometoken")
                .build();
        MockServerWebExchange exchange = MockServerWebExchange.from(request);
        failingFilter.filter(exchange, (ex) -> Mono.empty()).block();
        assertEquals(401, exchange.getResponse().getStatusCode().value());
    }

    @Test
    @DisplayName("Order precedence is -1")
    void testOrder() {
        assertEquals(-1, filter.getOrder());
    }

    @Test
    @DisplayName("Passenger forbidden on auth statistics endpoint")
    void testPassengerForbiddenAuthStatistics() {
        String token = createToken("user@x.com", "PASSENGER", 5L, 300);
        MockServerWebExchange ex = runFilter("/api/auth/statistics", "Bearer " + token, e -> Mono.empty());
        assertEquals(403, ex.getResponse().getStatusCode().value());
    }

    @Test
    @DisplayName("Passenger forbidden on auth users endpoint")
    void testPassengerForbiddenAuthUsers() {
        String token = createToken("user@x.com", "PASSENGER", 5L, 300);
        MockServerWebExchange ex = runFilter("/api/auth/users", "Bearer " + token, e -> Mono.empty());
        assertEquals(403, ex.getResponse().getStatusCode().value());
    }

    @Test
    @DisplayName("Passenger flight write endpoint (update) forbidden")
    void testPassengerForbiddenFlightWrite() {
        String token = createToken("user@x.com", "PASSENGER", 5L, 300);
        MockServerWebExchange ex = runFilter("/api/flights/update", "Bearer " + token, e -> Mono.empty());
        assertEquals(403, ex.getResponse().getStatusCode().value());
    }

    @Test
    @DisplayName("Passenger profile endpoint allowed")
    void testPassengerProfileAllowed() {
        String token = createToken("user@x.com", "PASSENGER", 5L, 300);
        AtomicBoolean called = new AtomicBoolean(false);
        runFilter("/api/auth/profile/view", "Bearer " + token, ex -> { called.set(true); return Mono.empty();});
        assertTrue(called.get());
    }

    @Test
    @DisplayName("Aircraft model endpoint forbidden for passenger (admin-only branch)")
    void testPassengerForbiddenAircraftModel() {
        String token = createToken("user@x.com", "PASSENGER", 5L, 300);
        MockServerWebExchange ex = runFilter("/api/aircraft/model", "Bearer " + token, e -> Mono.empty());
        assertEquals(403, ex.getResponse().getStatusCode().value());
    }
}
