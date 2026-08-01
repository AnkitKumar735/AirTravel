package com.airtravel.api_gateway.service;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private JwtService jwtService;
    private SecretKey key;
    private static final String SECRET = "airtravel-secret-key-for-jwt-token-generation-2024-secure-key";

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
        key = Keys.hmacShaKeyFor(SECRET.getBytes());
    }

    private String createToken(String email, String role, long userId, long secondsOffset, List<String> permissions) {
        return Jwts.builder()
                .issuedAt(Date.from(Instant.now()))
                .subject(email)
                .claim("role", role)
                .claim("userId", userId)
                .claim("permissions", permissions)
                .expiration(Date.from(Instant.now().plusSeconds(secondsOffset)))
                .signWith(key)
                .compact();
    }

    @Test
    @DisplayName("Should extract all standard claims correctly")
    void testExtractClaims() {
        String token = createToken("user@example.com", "ADMIN", 42L, 300, List.of("READ", "WRITE"));
        assertEquals("user@example.com", jwtService.extractEmail(token));
        assertEquals("ADMIN", jwtService.extractRole(token));
        assertEquals(42L, jwtService.extractUserId(token));
        assertEquals(List.of("READ", "WRITE"), jwtService.extractPermissions(token));
        assertNotNull(jwtService.extractExpiration(token));
    }

    @Test
    @DisplayName("Token validity and expiration checks")
    void testValidityAndExpiration() {
        String valid = createToken("a@b.com", "PASSENGER", 1L, 120, List.of("READ"));
        assertFalse(jwtService.isTokenExpired(valid));
        assertTrue(jwtService.validateToken(valid, "a@b.com"));
        assertFalse(jwtService.validateToken(valid, "x@b.com"));

        String expired = createToken("a@b.com", "PASSENGER", 1L, -60, List.of("READ"));
        assertThrows(ExpiredJwtException.class, () -> jwtService.isTokenExpired(expired));
    }

    @Test
    @DisplayName("isValidToken returns true for well-formed token")
    void testIsValidTokenTrue() {
        String token = createToken("check@b.com", "ADMIN", 9L, 120, List.of());
        assertTrue(jwtService.isValidToken(token));
    }

    @Test
    @DisplayName("Invalid token signature should fail validation")
    void testInvalidToken() {
        String invalid = "abc.def.ghi"; // malformed
        assertFalse(jwtService.isValidToken(invalid));
        assertFalse(jwtService.hasRole(invalid, "ADMIN"));
        assertFalse(jwtService.hasPermission(invalid, "READ"));
    }

    @Test
    @DisplayName("Role and permission checks")
    void testRoleAndPermission() {
        String token = createToken("r@b.com", "ADMIN", 2L, 200, List.of("CREATE", "DELETE"));
        assertTrue(jwtService.hasRole(token, "ADMIN"));
        assertFalse(jwtService.hasRole(token, "PASSENGER"));
        assertTrue(jwtService.hasPermission(token, "CREATE"));
        assertFalse(jwtService.hasPermission(token, "READ"));
    }

    @Test
    @DisplayName("hasPermission returns false when permissions claim missing (null list)")
    void testHasPermissionNullList() {
        String token = Jwts.builder()
                .issuedAt(Date.from(Instant.now()))
                .subject("nolist@x.com")
                .claim("role", "ADMIN")
                .claim("userId", 77L)
                .expiration(Date.from(Instant.now().plusSeconds(120)))
                .signWith(key)
                .compact();
        assertFalse(jwtService.hasPermission(token, "ANY"));
    }
}
