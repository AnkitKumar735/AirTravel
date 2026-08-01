package com.airtravel.api_gateway.filter;

import com.airtravel.api_gateway.service.JwtService;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import reactor.core.publisher.Mono;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

class JwtAuthenticationPublicEndpointsTest {

    private static final String SECRET = "airtravel-secret-key-for-jwt-token-generation-2024-secure-key";
    private final SecretKey key = Keys.hmacShaKeyFor(SECRET.getBytes());
    private final JwtAuthenticationFilter filter = new JwtAuthenticationFilter(new JwtService());

    private String token(String email, String role) {
        return Jwts.builder()
                .issuedAt(Date.from(Instant.now()))
                .subject(email)
                .claim("role", role)
                .claim("userId", 99L)
                .claim("permissions", List.of("READ"))
                .expiration(Date.from(Instant.now().plusSeconds(300)))
                .signWith(key)
                .compact();
    }

    private void assertPassesPublic(String path) {
        AtomicBoolean called = new AtomicBoolean(false);
        MockServerHttpRequest request = MockServerHttpRequest.get(path).build();
        MockServerWebExchange exchange = MockServerWebExchange.from(request);
        GatewayFilterChain chain = ex -> { called.set(true); return Mono.empty(); };
        filter.filter(exchange, chain).block();
        assertTrue(called.get(), "Chain should be invoked for public path: " + path);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "/actuator/health",
            "/api/auth/login",
            "/api/auth/register",
            "/api/auth/health",
            "/api/flights/search",
            "/api/flights/destinations",
            "/api/flights/origins",
            "/api/flights/health",
            "/api/passenger/flights/list",
            "/api/crew/health",
            "/api/aircraft/health",
            "/api/routes/health",
            "/api/bookings/health",
            "/swagger-ui.html",
            "/v3/api-docs"
    })
    @DisplayName("All declared public endpoints bypass authentication")
    void testAllPublicEndpoints(String path) {
        assertPassesPublic(path);
    }

    @Nested
    class CrewReadEndpoints {
        @ParameterizedTest
        @ValueSource(strings = {
                "/api/crew/available",
                "/api/crew/position",
                "/api/crew/stats",
                "/api/crew",
                "/api/crew/123"
        })
        @DisplayName("Passenger can access crew read endpoints (non-admin)")
        void crewReadAllowed(String path) {
            String t = token("p@x.com", "PASSENGER");
            MockServerHttpRequest request = MockServerHttpRequest.get(path)
                    .header("Authorization", "Bearer " + t)
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);
            AtomicBoolean called = new AtomicBoolean(false);
            filter.filter(exchange, ex -> { called.set(true); return Mono.empty(); }).block();
            assertTrue(called.get());
        }
    }

    @Nested
    class RouteReadEndpoints {
        @ParameterizedTest
        @ValueSource(strings = {
                "/api/routes/search",
                "/api/routes/origin",
                "/api/routes/destination",
                "/api/routes/origins",
                "/api/routes/destinations",
                "/api/routes/stats",
                "/api/routes",
                "/api/routes/456"
        })
        @DisplayName("Passenger can access route read endpoints (non-admin)")
        void routeReadAllowed(String path) {
            String t = token("p@x.com", "PASSENGER");
            MockServerHttpRequest request = MockServerHttpRequest.get(path)
                    .header("Authorization", "Bearer " + t)
                    .build();
            MockServerWebExchange exchange = MockServerWebExchange.from(request);
            AtomicBoolean called = new AtomicBoolean(false);
            filter.filter(exchange, ex -> { called.set(true); return Mono.empty(); }).block();
            assertTrue(called.get());
        }
    }

    @Test
    @DisplayName("Flight management non-admin write path still protected")
    void flightWritePathRequiresAdmin() {
        String passenger = token("p@x.com", "PASSENGER");
        MockServerHttpRequest request = MockServerHttpRequest.post("/api/flights/create")
                .header("Authorization", "Bearer " + passenger)
                .build();
        MockServerWebExchange exchange = MockServerWebExchange.from(request);
        filter.filter(exchange, ex -> Mono.empty()).block();
        assertEquals(403, exchange.getResponse().getStatusCode().value());
    }

    @Test
    @DisplayName("Aircraft health endpoint is public")
    void testAircraftHealthPublic() {
        assertPassesPublic("/api/aircraft/health");
    }
}
