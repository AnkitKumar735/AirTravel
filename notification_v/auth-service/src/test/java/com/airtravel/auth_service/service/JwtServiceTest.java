package com.airtravel.auth_service.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Date;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Comprehensive unit tests for JwtService
 * Tests all methods, token generation, validation, and extraction functionality
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("JwtService Tests")
class JwtServiceTest {

    private JwtService jwtService;

    // Test data
    private static final String TEST_EMAIL = "test@airtravel.com";
    private static final String TEST_ROLE = "PASSENGER";
    private static final Long TEST_USER_ID = 123L;
    private static final List<String> TEST_PERMISSIONS = Arrays.asList("FLIGHT_SEARCH", "BOOKING_MANAGE");

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
    }

    @Nested
    @DisplayName("Token Generation Tests")
    class TokenGenerationTests {

        @Test
        @DisplayName("Should generate valid JWT token with all claims")
        void shouldGenerateValidTokenWithAllClaims() {
            // When
            String token = jwtService.generateToken(TEST_EMAIL, TEST_ROLE, TEST_USER_ID, TEST_PERMISSIONS);

            // Then
            assertThat(token).isNotNull();
            assertThat(token).isNotEmpty();
            assertThat(token.split("\\.")).hasSize(3); // JWT has 3 parts separated by dots

            // Verify token is valid
            assertTrue(jwtService.isValidToken(token));
        }

        @Test
        @DisplayName("Should generate refresh token")
        void shouldGenerateRefreshToken() {
            // When
            String refreshToken = jwtService.generateRefreshToken(TEST_EMAIL);

            // Then
            assertThat(refreshToken).isNotNull();
            assertThat(refreshToken).isNotEmpty();
            assertThat(refreshToken.split("\\.")).hasSize(3);

            // Verify refresh token is valid
            assertTrue(jwtService.isValidToken(refreshToken));
        }

        @Test
        @DisplayName("Should generate different tokens for same user")
        void shouldGenerateDifferentTokensForSameUser() {
            // When
            String token1 = jwtService.generateToken(TEST_EMAIL, TEST_ROLE, TEST_USER_ID, TEST_PERMISSIONS);
            String token2 = jwtService.generateToken(TEST_EMAIL, TEST_ROLE, TEST_USER_ID, TEST_PERMISSIONS);

            // Then
            assertThat(token1).isNotEqualTo(token2);
        }
    }

    @Nested
    @DisplayName("Claims Extraction Tests")
    class ClaimsExtractionTests {

        private String validToken;

        @BeforeEach
        void setUpToken() {
            validToken = jwtService.generateToken(TEST_EMAIL, TEST_ROLE, TEST_USER_ID, TEST_PERMISSIONS);
        }

        @Test
        @DisplayName("Should extract email from token")
        void shouldExtractEmailFromToken() {
            // When
            String extractedEmail = jwtService.extractEmail(validToken);

            // Then
            assertThat(extractedEmail).isEqualTo(TEST_EMAIL);
        }

        @Test
        @DisplayName("Should extract role from token")
        void shouldExtractRoleFromToken() {
            // When
            String extractedRole = jwtService.extractRole(validToken);

            // Then
            assertThat(extractedRole).isEqualTo(TEST_ROLE);
        }

        @Test
        @DisplayName("Should extract user ID from token")
        void shouldExtractUserIdFromToken() {
            // When
            Long extractedUserId = jwtService.extractUserId(validToken);

            // Then
            assertThat(extractedUserId).isEqualTo(TEST_USER_ID);
        }

        @Test
        @DisplayName("Should extract permissions from token")
        void shouldExtractPermissionsFromToken() {
            // When
            List<String> extractedPermissions = jwtService.extractPermissions(validToken);

            // Then
            assertThat(extractedPermissions).isEqualTo(TEST_PERMISSIONS);
            assertThat(extractedPermissions).hasSize(2);
            assertThat(extractedPermissions).contains("FLIGHT_SEARCH", "BOOKING_MANAGE");
        }

        @Test
        @DisplayName("Should extract expiration date from token")
        void shouldExtractExpirationFromToken() {
            // When
            Date expiration = jwtService.extractExpiration(validToken);

            // Then
            assertThat(expiration).isNotNull();
            assertThat(expiration).isAfter(new Date());
        }

        @Test
        @DisplayName("Should extract custom claim using generic method")
        void shouldExtractCustomClaimUsingGenericMethod() {
            // When
            String role = jwtService.extractClaim(validToken, claims -> claims.get("role", String.class));

            // Then
            assertThat(role).isEqualTo(TEST_ROLE);
        }
    }

    @Nested
    @DisplayName("Token Validation Tests")
    class TokenValidationTests {

        private String validToken;

        @BeforeEach
        void setUpToken() {
            validToken = jwtService.generateToken(TEST_EMAIL, TEST_ROLE, TEST_USER_ID, TEST_PERMISSIONS);
        }

        @Test
        @DisplayName("Should validate token with correct email")
        void shouldValidateTokenWithCorrectEmail() {
            // When
            Boolean isValid = jwtService.validateToken(validToken, TEST_EMAIL);

            // Then
            assertTrue(isValid);
        }

        @Test
        @DisplayName("Should not validate token with incorrect email")
        void shouldNotValidateTokenWithIncorrectEmail() {
            // When
            Boolean isValid = jwtService.validateToken(validToken, "wrong@email.com");

            // Then
            assertFalse(isValid);
        }

        @Test
        @DisplayName("Should identify valid token format")
        void shouldIdentifyValidTokenFormat() {
            // When
            Boolean isValid = jwtService.isValidToken(validToken);

            // Then
            assertTrue(isValid);
        }

        @Test
        @DisplayName("Should identify invalid token format")
        void shouldIdentifyInvalidTokenFormat() {
            // Given
            String invalidToken = "invalid.token.format";

            // When
            Boolean isValid = jwtService.isValidToken(invalidToken);

            // Then
            assertFalse(isValid);
        }

        @Test
        @DisplayName("Should identify malformed token")
        void shouldIdentifyMalformedToken() {
            // Given
            String malformedToken = "not-a-jwt-token";

            // When
            Boolean isValid = jwtService.isValidToken(malformedToken);

            // Then
            assertFalse(isValid);
        }

        @Test
        @DisplayName("Should check if token is not expired")
        void shouldCheckIfTokenIsNotExpired() {
            // When
            Boolean isExpired = jwtService.isTokenExpired(validToken);

            // Then
            assertFalse(isExpired);
        }
    }

    @Nested
    @DisplayName("Permission Generation Tests")
    class PermissionGenerationTests {

        @Test
        @DisplayName("Should generate admin permissions")
        void shouldGenerateAdminPermissions() {
            // When
            List<String> adminPermissions = jwtService.generatePermissions("ADMIN");

            // Then
            assertThat(adminPermissions).hasSize(6);
            assertThat(adminPermissions).contains(
                    "FLIGHT_MANAGE",
                    "AIRCRAFT_ASSIGN",
                    "CREW_ASSIGN",
                    "ROUTE_ASSIGN",
                    "STATUS_UPDATE",
                    "USER_MANAGE"
            );
        }

        @Test
        @DisplayName("Should generate passenger permissions")
        void shouldGeneratePassengerPermissions() {
            // When
            List<String> passengerPermissions = jwtService.generatePermissions("PASSENGER");

            // Then
            assertThat(passengerPermissions).hasSize(3);
            assertThat(passengerPermissions).contains(
                    "FLIGHT_SEARCH",
                    "BOOKING_MANAGE",
                    "BOOKING_HISTORY"
            );
        }

        @Test
        @DisplayName("Should return empty permissions for unknown role")
        void shouldReturnEmptyPermissionsForUnknownRole() {
            // When
            List<String> unknownPermissions = jwtService.generatePermissions("UNKNOWN_ROLE");

            // Then
            assertThat(unknownPermissions).isEmpty();
        }

        @Test
        @DisplayName("Should return empty permissions for null role")
        void shouldReturnEmptyPermissionsForNullRole() {
            // When
            List<String> nullPermissions = jwtService.generatePermissions(null);

            // Then
            assertThat(nullPermissions).isEmpty();
        }
    }

    @Nested
    @DisplayName("Configuration Tests")
    class ConfigurationTests {

        @Test
        @DisplayName("Should return correct expiration time")
        void shouldReturnCorrectExpirationTime() {
            // When
            long expirationTime = jwtService.getExpirationTime();

            // Then
            assertThat(expirationTime).isEqualTo(86400000L); // 24 hours
        }

        @Test
        @DisplayName("Should generate tokens that expire after configured time")
        void shouldGenerateTokensThatExpireAfterConfiguredTime() {
            // Given
            Date beforeGeneration = new Date();

            // When
            String token = jwtService.generateToken(TEST_EMAIL, TEST_ROLE, TEST_USER_ID, TEST_PERMISSIONS);
            Date expiration = jwtService.extractExpiration(token);

            // Then
            long expectedExpirationTime = beforeGeneration.getTime() + jwtService.getExpirationTime();
            assertThat(expiration.getTime()).isGreaterThanOrEqualTo(expectedExpirationTime - 1000); // Allow 1 second tolerance
            assertThat(expiration.getTime()).isLessThanOrEqualTo(expectedExpirationTime + 1000);
        }
    }

    @Nested
    @DisplayName("Error Handling Tests")
    class ErrorHandlingTests {

        @Test
        @DisplayName("Should handle null token gracefully")
        void shouldHandleNullTokenGracefully() {
            // When & Then
            assertThatThrownBy(() -> jwtService.extractEmail(null))
                    .isInstanceOf(Exception.class);

            assertFalse(jwtService.isValidToken(null));
        }

        @Test
        @DisplayName("Should handle empty token gracefully")
        void shouldHandleEmptyTokenGracefully() {
            // When & Then
            assertFalse(jwtService.isValidToken(""));
        }

        @Test
        @DisplayName("Should handle token with invalid signature")
        void shouldHandleTokenWithInvalidSignature() {
            // Given - Create a token and modify it to make signature invalid
            String validToken = jwtService.generateToken(TEST_EMAIL, TEST_ROLE, TEST_USER_ID, TEST_PERMISSIONS);
            String invalidToken = validToken + "tampered";

            // When & Then
            assertFalse(jwtService.isValidToken(invalidToken));
        }
    }
}
