package com.airtravel.flight_service.config;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import javax.crypto.SecretKey;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for JwtAuthenticationFilter to ensure security context population logic works as expected.
 */
class JwtAuthenticationFilterTest {

    private JwtAuthenticationFilter filter;
    private SecretKey signingKey;

    private static final String SECRET = "airtravel-secret-key-for-jwt-token-generation-2024-secure-key";

    @BeforeEach
    void setUp() {
        filter = new JwtAuthenticationFilter();
        signingKey = Keys.hmacShaKeyFor(SECRET.getBytes());
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private String buildToken(String email, String role, Long userId, long ttlMillis) {
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .subject(email)
                .claim("role", role)
                .claim("userId", userId)
                .issuedAt(new Date(now))
                .expiration(new Date(now + ttlMillis))
                .signWith(signingKey)
                .compact();
    }

    @Test
    void doFilterInternal_WithValidJwt_SetsAuthentication() throws Exception {
        String token = buildToken("user@example.com", "ADMIN", 42L, 60_000);

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer " + token);
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilterInternal(request, response, new MockFilterChain());

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        assertNotNull(auth);
        assertEquals("user@example.com", auth.getPrincipal());
        assertTrue(auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));
        assertEquals(42L, request.getAttribute("userId"));
    }

    @Test
    void doFilterInternal_InvalidJwt_DoesNotAuthenticate() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer invalid.token.value");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilterInternal(request, response, new MockFilterChain());

        assertNull(SecurityContextHolder.getContext().getAuthentication(), "Authentication should not be set for invalid token");
    }

    @Test
    void doFilterInternal_FallbackHeadersWithoutJwt_SetsAuthentication() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("X-User-Email", "fallback@example.com");
        request.addHeader("X-User-Role", "passenger");
        request.addHeader("X-User-Id", "99");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilterInternal(request, response, new MockFilterChain());

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        assertNotNull(auth);
        assertEquals("fallback@example.com", auth.getPrincipal());
        assertTrue(auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_PASSENGER")));
        assertEquals(99L, request.getAttribute("userId"));
    }

    @Test
    void doFilterInternal_FallbackHeadersWithMalformedUserId_IgnoresUserIdButAuthenticates() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("X-User-Email", "badid@example.com");
        request.addHeader("X-User-Role", "ADMIN");
        request.addHeader("X-User-Id", "not-a-number");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilterInternal(request, response, new MockFilterChain());

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        assertNotNull(auth);
        assertEquals("badid@example.com", auth.getPrincipal());
        assertNull(request.getAttribute("userId"), "Malformed userId should not be set as attribute");
    }
}

