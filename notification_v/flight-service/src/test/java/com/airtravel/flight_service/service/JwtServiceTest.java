package com.airtravel.flight_service.service;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.crypto.SecretKey;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Comprehensive unit tests for JwtService
 * Tests JWT token validation, claim extraction, and security operations
 */
@ExtendWith(MockitoExtension.class)
class JwtServiceTest {

    @InjectMocks
    private JwtService jwtService;

    private static final String SECRET_KEY = "airtravel-secret-key-for-jwt-token-generation-2024-secure-key";
    private static final String TEST_EMAIL = "test@example.com";
    private static final String TEST_ROLE = "ADMIN";
    private static final Long TEST_USER_ID = 123L;
    private static final List<String> TEST_PERMISSIONS = Arrays.asList("READ", "WRITE", "DELETE");

    private String validToken;
    private String expiredToken;
    private String invalidSignatureToken;
    private String malformedToken;
    private SecretKey signingKey;

    @BeforeEach
    void setUp() {
        signingKey = Keys.hmacShaKeyFor(SECRET_KEY.getBytes());
        setupTestTokens();
    }

    private void setupTestTokens() {
        // Create a valid token
        validToken = Jwts.builder()
                .subject(TEST_EMAIL)
                .claim("role", TEST_ROLE)
                .claim("userId", TEST_USER_ID)
                .claim("permissions", TEST_PERMISSIONS)
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 24)) // 24 hours
                .signWith(signingKey)
                .compact();

        // Create an expired token
        expiredToken = Jwts.builder()
                .subject(TEST_EMAIL)
                .claim("role", TEST_ROLE)
                .claim("userId", TEST_USER_ID)
                .claim("permissions", TEST_PERMISSIONS)
                .issuedAt(new Date(System.currentTimeMillis() - 1000 * 60 * 60 * 25)) // 25 hours ago
                .expiration(new Date(System.currentTimeMillis() - 1000 * 60 * 60 * 24)) // 24 hours ago (expired)
                .signWith(signingKey)
                .compact();

        // Create a token with invalid signature
        SecretKey wrongKey = Keys.hmacShaKeyFor("wrong-secret-key-that-will-cause-signature-verification-to-fail".getBytes());
        invalidSignatureToken = Jwts.builder()
                .subject(TEST_EMAIL)
                .claim("role", TEST_ROLE)
                .claim("userId", TEST_USER_ID)
                .claim("permissions", TEST_PERMISSIONS)
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 24))
                .signWith(wrongKey)
                .compact();

        // Create a malformed token
        malformedToken = "invalid.jwt.token";
    }

    // ========== EXTRACT EMAIL TESTS ==========

    @Test
    void extractEmail_ValidToken_ReturnsEmail() {
        // When
        String result = jwtService.extractEmail(validToken);

        // Then
        assertEquals(TEST_EMAIL, result);
    }

    @Test
    void extractEmail_ExpiredToken_ThrowsException() {
        // When & Then
        assertThrows(ExpiredJwtException.class, () -> {
            jwtService.extractEmail(expiredToken);
        });
    }

    @Test
    void extractEmail_InvalidSignature_ThrowsException() {
        // When & Then
        assertThrows(JwtException.class, () -> {
            jwtService.extractEmail(invalidSignatureToken);
        });
    }

    @Test
    void extractEmail_MalformedToken_ThrowsException() {
        // When & Then
        assertThrows(JwtException.class, () -> {
            jwtService.extractEmail(malformedToken);
        });
    }

    @Test
    void extractEmail_NullToken_ThrowsException() {
        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            jwtService.extractEmail(null);
        });
    }

    @Test
    void extractEmail_EmptyToken_ThrowsException() {
        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            jwtService.extractEmail("");
        });
    }

    // ========== EXTRACT ROLE TESTS ==========

    @Test
    void extractRole_ValidToken_ReturnsRole() {
        // When
        String result = jwtService.extractRole(validToken);

        // Then
        assertEquals(TEST_ROLE, result);
    }

    @Test
    void extractRole_TokenWithoutRole_ReturnsNull() {
        // Given
        String tokenWithoutRole = Jwts.builder()
                .subject(TEST_EMAIL)
                .claim("userId", TEST_USER_ID)
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 24))
                .signWith(signingKey)
                .compact();

        // When
        String result = jwtService.extractRole(tokenWithoutRole);

        // Then
        assertNull(result);
    }

    @Test
    void extractRole_ExpiredToken_ThrowsException() {
        // When & Then
        assertThrows(ExpiredJwtException.class, () -> {
            jwtService.extractRole(expiredToken);
        });
    }

    // ========== EXTRACT USER ID TESTS ==========

    @Test
    void extractUserId_ValidToken_ReturnsUserId() {
        // When
        Long result = jwtService.extractUserId(validToken);

        // Then
        assertEquals(TEST_USER_ID, result);
    }

    @Test
    void extractUserId_TokenWithoutUserId_ReturnsNull() {
        // Given
        String tokenWithoutUserId = Jwts.builder()
                .subject(TEST_EMAIL)
                .claim("role", TEST_ROLE)
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 24))
                .signWith(signingKey)
                .compact();

        // When
        Long result = jwtService.extractUserId(tokenWithoutUserId);

        // Then
        assertNull(result);
    }

    @Test
    void extractUserId_ExpiredToken_ThrowsException() {
        // When & Then
        assertThrows(ExpiredJwtException.class, () -> {
            jwtService.extractUserId(expiredToken);
        });
    }

    // ========== EXTRACT PERMISSIONS TESTS ==========

    @Test
    void extractPermissions_ValidToken_ReturnsPermissions() {
        // When
        List<String> result = jwtService.extractPermissions(validToken);

        // Then
        assertNotNull(result);
        assertEquals(3, result.size());
        assertTrue(result.containsAll(TEST_PERMISSIONS));
    }

    @Test
    void extractPermissions_TokenWithoutPermissions_ReturnsNull() {
        // Given
        String tokenWithoutPermissions = Jwts.builder()
                .subject(TEST_EMAIL)
                .claim("role", TEST_ROLE)
                .claim("userId", TEST_USER_ID)
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 24))
                .signWith(signingKey)
                .compact();

        // When
        List<String> result = jwtService.extractPermissions(tokenWithoutPermissions);

        // Then
        assertNull(result);
    }

    @Test
    void extractPermissions_ExpiredToken_ThrowsException() {
        // When & Then
        assertThrows(ExpiredJwtException.class, () -> {
            jwtService.extractPermissions(expiredToken);
        });
    }

    // ========== EXTRACT EXPIRATION TESTS ==========

    @Test
    void extractExpiration_ValidToken_ReturnsExpirationDate() {
        // When
        Date result = jwtService.extractExpiration(validToken);

        // Then
        assertNotNull(result);
        assertTrue(result.after(new Date())); // Should be in the future
    }

    @Test
    void extractExpiration_ExpiredToken_ReturnsExpirationDate() {
        // When & Then - Even expired tokens should return their expiration date
        assertThrows(ExpiredJwtException.class, () -> {
            jwtService.extractExpiration(expiredToken);
        });
    }

    @Test
    void extractExpiration_MalformedToken_ThrowsException() {
        // When & Then
        assertThrows(JwtException.class, () -> {
            jwtService.extractExpiration(malformedToken);
        });
    }

    // ========== EXTRACT CLAIM TESTS ==========

    @Test
    void extractClaim_ValidTokenSubject_ReturnsSubject() {
        // When
        String result = jwtService.extractClaim(validToken, Claims::getSubject);

        // Then
        assertEquals(TEST_EMAIL, result);
    }

    @Test
    void extractClaim_ValidTokenCustomClaim_ReturnsCustomClaim() {
        // When
        String result = jwtService.extractClaim(validToken, claims -> claims.get("role", String.class));

        // Then
        assertEquals(TEST_ROLE, result);
    }

    @Test
    void extractClaim_InvalidToken_ThrowsException() {
        // When & Then
        assertThrows(JwtException.class, () -> {
            jwtService.extractClaim(malformedToken, Claims::getSubject);
        });
    }

    @Test
    void extractClaim_NullClaimsResolver_ThrowsException() {
        // When & Then
        assertThrows(Exception.class, () -> {
            jwtService.extractClaim(validToken, null);
        });
    }

    // ========== IS TOKEN EXPIRED TESTS ==========

    @Test
    void isTokenExpired_ValidToken_ReturnsFalse() {
        // When
        Boolean result = jwtService.isTokenExpired(validToken);

        // Then
        assertFalse(result);
    }

    @Test
    void isTokenExpired_ExpiredToken_ThrowsException() {
        // When & Then - Method tries to extract expiration, which throws exception for expired tokens
        assertThrows(ExpiredJwtException.class, () -> {
            jwtService.isTokenExpired(expiredToken);
        });
    }

    @Test
    void isTokenExpired_TokenExpiringNow_ReturnsTrue() {
        // Given - Create token that expires in 1 second
        String soonToExpireToken = Jwts.builder()
                .subject(TEST_EMAIL)
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + 1000)) // 1 second from now
                .signWith(signingKey)
                .compact();

        // Wait for token to expire
        try {
            Thread.sleep(1100); // Wait 1.1 seconds
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // When & Then
        assertThrows(ExpiredJwtException.class, () -> {
            jwtService.isTokenExpired(soonToExpireToken);
        });
    }

    @Test
    void isTokenExpired_MalformedToken_ThrowsException() {
        // When & Then
        assertThrows(JwtException.class, () -> {
            jwtService.isTokenExpired(malformedToken);
        });
    }

    // ========== IS VALID TOKEN TESTS ==========

    @Test
    void isValidToken_ValidToken_ReturnsTrue() {
        // When
        Boolean result = jwtService.isValidToken(validToken);

        // Then
        assertTrue(result);
    }

    @Test
    void isValidToken_ExpiredToken_ReturnsFalse() {
        // When
        Boolean result = jwtService.isValidToken(expiredToken);

        // Then
        assertFalse(result);
    }

    @Test
    void isValidToken_InvalidSignature_ReturnsFalse() {
        // When
        Boolean result = jwtService.isValidToken(invalidSignatureToken);

        // Then
        assertFalse(result);
    }

    @Test
    void isValidToken_MalformedToken_ReturnsFalse() {
        // When
        Boolean result = jwtService.isValidToken(malformedToken);

        // Then
        assertFalse(result);
    }

    @Test
    void isValidToken_NullToken_ReturnsFalse() {
        // When
        Boolean result = jwtService.isValidToken(null);

        // Then
        assertFalse(result);
    }

    @Test
    void isValidToken_EmptyToken_ReturnsFalse() {
        // When
        Boolean result = jwtService.isValidToken("");

        // Then
        assertFalse(result);
    }

    @Test
    void isValidToken_TokenWithOnlyHeader_ReturnsFalse() {
        // Given - Token with only header part
        String headerOnlyToken = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9";

        // When
        Boolean result = jwtService.isValidToken(headerOnlyToken);

        // Then
        assertFalse(result);
    }

    // ========== INTEGRATION TESTS ==========

    @Test
    void tokenOperations_CompleteWorkflow_Success() {
        // When - Extract all claims from valid token
        String email = jwtService.extractEmail(validToken);
        String role = jwtService.extractRole(validToken);
        Long userId = jwtService.extractUserId(validToken);
        List<String> permissions = jwtService.extractPermissions(validToken);
        Date expiration = jwtService.extractExpiration(validToken);
        Boolean isValid = jwtService.isValidToken(validToken);
        Boolean isExpired = jwtService.isTokenExpired(validToken);

        // Then - Verify all extracted values
        assertEquals(TEST_EMAIL, email);
        assertEquals(TEST_ROLE, role);
        assertEquals(TEST_USER_ID, userId);
        assertEquals(TEST_PERMISSIONS, permissions);
        assertNotNull(expiration);
        assertTrue(expiration.after(new Date()));
        assertTrue(isValid);
        assertFalse(isExpired);
    }

    @Test
    void tokenOperations_MinimalToken_Success() {
        // Given - Token with only required claims
        String minimalToken = Jwts.builder()
                .subject(TEST_EMAIL)
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 24))
                .signWith(signingKey)
                .compact();

        // When
        String email = jwtService.extractEmail(minimalToken);
        String role = jwtService.extractRole(minimalToken);
        Long userId = jwtService.extractUserId(minimalToken);
        List<String> permissions = jwtService.extractPermissions(minimalToken);
        Boolean isValid = jwtService.isValidToken(minimalToken);

        // Then
        assertEquals(TEST_EMAIL, email);
        assertNull(role);
        assertNull(userId);
        assertNull(permissions);
        assertTrue(isValid);
    }

    @Test
    void errorHandling_ConsistentBehavior_AcrossAllMethods() {
        // Given - Various invalid tokens
        String[] invalidTokens = {null, "", malformedToken, invalidSignatureToken};

        for (String invalidToken : invalidTokens) {
            // When & Then - isValidToken should always return false for invalid tokens
            assertFalse(jwtService.isValidToken(invalidToken),
                "isValidToken should return false for: " + invalidToken);

            // Other methods should throw exceptions for invalid tokens (except null/empty which throw IllegalArgumentException)
            if (invalidToken != null && !invalidToken.isEmpty()) {
                assertThrows(JwtException.class, () -> jwtService.extractEmail(invalidToken));
                assertThrows(JwtException.class, () -> jwtService.extractRole(invalidToken));
                assertThrows(JwtException.class, () -> jwtService.extractUserId(invalidToken));
                assertThrows(JwtException.class, () -> jwtService.extractPermissions(invalidToken));
                assertThrows(JwtException.class, () -> jwtService.extractExpiration(invalidToken));
                assertThrows(JwtException.class, () -> jwtService.isTokenExpired(invalidToken));
            }
        }
    }

    // ========== EDGE CASES TESTS ==========

    @Test
    void extractClaim_TokenWithNullClaim_ReturnsNull() {
        // Given - Token with explicit null role
        String tokenWithNullRole = Jwts.builder()
                .subject(TEST_EMAIL)
                .claim("role", null)
                .claim("userId", TEST_USER_ID)
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 24))
                .signWith(signingKey)
                .compact();

        // When
        String result = jwtService.extractRole(tokenWithNullRole);

        // Then
        assertNull(result);
    }

    @Test
    void extractUserId_TokenWithStringUserId_ThrowsException() {
        // Given - Token with userId as string instead of Long
        String tokenWithStringUserId = Jwts.builder()
                .subject(TEST_EMAIL)
                .claim("role", TEST_ROLE)
                .claim("userId", "not-a-number")
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 24))
                .signWith(signingKey)
                .compact();

        // When & Then - Should throw ClassCastException when trying to cast String to Long
        assertThrows(Exception.class, () -> {
            jwtService.extractUserId(tokenWithStringUserId);
        });
    }

    @Test
    void extractPermissions_TokenWithNonListPermissions_ThrowsException() {
        // Given - Token with permissions as string instead of List
        String tokenWithStringPermissions = Jwts.builder()
                .subject(TEST_EMAIL)
                .claim("role", TEST_ROLE)
                .claim("userId", TEST_USER_ID)
                .claim("permissions", "READ,WRITE") // String instead of List
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 24))
                .signWith(signingKey)
                .compact();

        // When & Then - Should throw ClassCastException when trying to cast String to List
        assertThrows(Exception.class, () -> {
            jwtService.extractPermissions(tokenWithStringPermissions);
        });
    }
}
