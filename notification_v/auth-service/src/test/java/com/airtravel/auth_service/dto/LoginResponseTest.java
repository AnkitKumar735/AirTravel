package com.airtravel.auth_service.dto;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

/**
 * Comprehensive tests for LoginResponse DTO to achieve 100% coverage
 */
@DisplayName("LoginResponse Tests")
class LoginResponseTest {

    private LoginResponse loginResponse;

    @BeforeEach
    void setUp() {
        loginResponse = new LoginResponse();
    }

    @Test
    @DisplayName("Should create LoginResponse with default constructor")
    void shouldCreateLoginResponseWithDefaultConstructor() {
        // When
        LoginResponse response = new LoginResponse();

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getToken()).isNull();
        assertThat(response.getRefreshToken()).isNull();
        assertThat(response.getTokenType()).isEqualTo("Bearer");
        assertThat(response.getExpiresIn()).isNull();
        assertThat(response.getUserId()).isNull();
        assertThat(response.getEmail()).isNull();
        assertThat(response.getRole()).isNull();
        assertThat(response.getFirstName()).isNull();
        assertThat(response.getLastName()).isNull();
        assertThat(response.getPermissions()).isNull();
        assertThat(response.getLoginTime()).isNotNull();
    }

    @Test
    @DisplayName("Should create LoginResponse with parameterized constructor")
    void shouldCreateLoginResponseWithParameterizedConstructor() {
        // Given
        String token = "jwt.token.here";
        String refreshToken = "refresh.token.here";
        Long expiresIn = 3600L;
        Long userId = 123L;
        String email = "test@example.com";
        String role = "PASSENGER";
        String firstName = "John";
        String lastName = "Doe";
        List<String> permissions = Arrays.asList("FLIGHT_SEARCH", "BOOKING_MANAGE");

        // When
        LoginResponse response = new LoginResponse(token, refreshToken, expiresIn,
                userId, email, role, firstName, lastName, permissions);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getToken()).isEqualTo(token);
        assertThat(response.getRefreshToken()).isEqualTo(refreshToken);
        assertThat(response.getTokenType()).isEqualTo("Bearer");
        assertThat(response.getExpiresIn()).isEqualTo(expiresIn);
        assertThat(response.getUserId()).isEqualTo(userId);
        assertThat(response.getEmail()).isEqualTo(email);
        assertThat(response.getRole()).isEqualTo(role);
        assertThat(response.getFirstName()).isEqualTo(firstName);
        assertThat(response.getLastName()).isEqualTo(lastName);
        assertThat(response.getPermissions()).isEqualTo(permissions);
        assertThat(response.getLoginTime()).isNotNull();
    }

    @Test
    @DisplayName("Should set and get token correctly")
    void shouldSetAndGetTokenCorrectly() {
        // Given
        String token = "jwt.token.example";

        // When
        loginResponse.setToken(token);

        // Then
        assertThat(loginResponse.getToken()).isEqualTo(token);
    }

    @Test
    @DisplayName("Should set and get refresh token correctly")
    void shouldSetAndGetRefreshTokenCorrectly() {
        // Given
        String refreshToken = "refresh.token.example";

        // When
        loginResponse.setRefreshToken(refreshToken);

        // Then
        assertThat(loginResponse.getRefreshToken()).isEqualTo(refreshToken);
    }

    @Test
    @DisplayName("Should set and get token type correctly")
    void shouldSetAndGetTokenTypeCorrectly() {
        // Given
        String tokenType = "Custom";

        // When
        loginResponse.setTokenType(tokenType);

        // Then
        assertThat(loginResponse.getTokenType()).isEqualTo(tokenType);
    }

    @Test
    @DisplayName("Should have default token type as Bearer")
    void shouldHaveDefaultTokenTypeAsBearer() {
        // When & Then
        assertThat(loginResponse.getTokenType()).isEqualTo("Bearer");
    }

    @Test
    @DisplayName("Should set and get expires in correctly")
    void shouldSetAndGetExpiresInCorrectly() {
        // Given
        Long expiresIn = 7200L;

        // When
        loginResponse.setExpiresIn(expiresIn);

        // Then
        assertThat(loginResponse.getExpiresIn()).isEqualTo(expiresIn);
    }

    @Test
    @DisplayName("Should set and get user id correctly")
    void shouldSetAndGetUserIdCorrectly() {
        // Given
        Long userId = 456L;

        // When
        loginResponse.setUserId(userId);

        // Then
        assertThat(loginResponse.getUserId()).isEqualTo(userId);
    }

    @Test
    @DisplayName("Should set and get email correctly")
    void shouldSetAndGetEmailCorrectly() {
        // Given
        String email = "user@example.com";

        // When
        loginResponse.setEmail(email);

        // Then
        assertThat(loginResponse.getEmail()).isEqualTo(email);
    }

    @Test
    @DisplayName("Should set and get role correctly")
    void shouldSetAndGetRoleCorrectly() {
        // Given
        String role = "ADMIN";

        // When
        loginResponse.setRole(role);

        // Then
        assertThat(loginResponse.getRole()).isEqualTo(role);
    }

    @Test
    @DisplayName("Should set and get first name correctly")
    void shouldSetAndGetFirstNameCorrectly() {
        // Given
        String firstName = "Jane";

        // When
        loginResponse.setFirstName(firstName);

        // Then
        assertThat(loginResponse.getFirstName()).isEqualTo(firstName);
    }

    @Test
    @DisplayName("Should set and get last name correctly")
    void shouldSetAndGetLastNameCorrectly() {
        // Given
        String lastName = "Smith";

        // When
        loginResponse.setLastName(lastName);

        // Then
        assertThat(loginResponse.getLastName()).isEqualTo(lastName);
    }

    @Test
    @DisplayName("Should set and get permissions correctly")
    void shouldSetAndGetPermissionsCorrectly() {
        // Given
        List<String> permissions = Arrays.asList("USER_MANAGE", "FLIGHT_MANAGE");

        // When
        loginResponse.setPermissions(permissions);

        // Then
        assertThat(loginResponse.getPermissions()).isEqualTo(permissions);
    }

    @Test
    @DisplayName("Should set and get login time correctly")
    void shouldSetAndGetLoginTimeCorrectly() {
        // Given
        LocalDateTime loginTime = LocalDateTime.of(2023, 10, 5, 14, 30, 0);

        // When
        loginResponse.setLoginTime(loginTime);

        // Then
        assertThat(loginResponse.getLoginTime()).isEqualTo(loginTime);
    }

    @Test
    @DisplayName("Should handle null values correctly")
    void shouldHandleNullValuesCorrectly() {
        // When
        loginResponse.setToken(null);
        loginResponse.setRefreshToken(null);
        loginResponse.setTokenType(null);
        loginResponse.setExpiresIn(null);
        loginResponse.setUserId(null);
        loginResponse.setEmail(null);
        loginResponse.setRole(null);
        loginResponse.setFirstName(null);
        loginResponse.setLastName(null);
        loginResponse.setPermissions(null);
        loginResponse.setLoginTime(null);

        // Then
        assertThat(loginResponse.getToken()).isNull();
        assertThat(loginResponse.getRefreshToken()).isNull();
        assertThat(loginResponse.getTokenType()).isNull();
        assertThat(loginResponse.getExpiresIn()).isNull();
        assertThat(loginResponse.getUserId()).isNull();
        assertThat(loginResponse.getEmail()).isNull();
        assertThat(loginResponse.getRole()).isNull();
        assertThat(loginResponse.getFirstName()).isNull();
        assertThat(loginResponse.getLastName()).isNull();
        assertThat(loginResponse.getPermissions()).isNull();
        assertThat(loginResponse.getLoginTime()).isNull();
    }

    @Test
    @DisplayName("Should handle empty permissions list")
    void shouldHandleEmptyPermissionsList() {
        // Given
        List<String> emptyPermissions = Collections.emptyList();

        // When
        loginResponse.setPermissions(emptyPermissions);

        // Then
        assertThat(loginResponse.getPermissions()).isEmpty();
    }

    @Test
    @DisplayName("Should handle large permissions list")
    void shouldHandleLargePermissionsList() {
        // Given
        List<String> largePermissions = Arrays.asList(
                "PERM1", "PERM2", "PERM3", "PERM4", "PERM5",
                "PERM6", "PERM7", "PERM8", "PERM9", "PERM10"
        );

        // When
        loginResponse.setPermissions(largePermissions);

        // Then
        assertThat(loginResponse.getPermissions()).hasSize(10);
        assertThat(loginResponse.getPermissions()).containsAll(largePermissions);
    }

    @Test
    @DisplayName("Should handle special characters in string fields")
    void shouldHandleSpecialCharactersInStringFields() {
        // Given
        String specialEmail = "test+user@sub-domain.co.uk";
        String specialFirstName = "José";
        String specialLastName = "O'Connor-Smith";

        // When
        loginResponse.setEmail(specialEmail);
        loginResponse.setFirstName(specialFirstName);
        loginResponse.setLastName(specialLastName);

        // Then
        assertThat(loginResponse.getEmail()).isEqualTo(specialEmail);
        assertThat(loginResponse.getFirstName()).isEqualTo(specialFirstName);
        assertThat(loginResponse.getLastName()).isEqualTo(specialLastName);
    }

    @Test
    @DisplayName("Should handle edge case values")
    void shouldHandleEdgeCaseValues() {
        // Given
        Long maxUserId = Long.MAX_VALUE;
        Long maxExpiresIn = Long.MAX_VALUE;

        // When
        loginResponse.setUserId(maxUserId);
        loginResponse.setExpiresIn(maxExpiresIn);

        // Then
        assertThat(loginResponse.getUserId()).isEqualTo(maxUserId);
        assertThat(loginResponse.getExpiresIn()).isEqualTo(maxExpiresIn);
    }

    @Test
    @DisplayName("Should maintain login time when set")
    void shouldMaintainLoginTimeWhenSet() {
        // Given
        LocalDateTime beforeCreation = LocalDateTime.now().minusSeconds(1);

        // When
        LoginResponse response = new LoginResponse();
        LocalDateTime afterCreation = LocalDateTime.now().plusSeconds(1);

        // Then
        assertThat(response.getLoginTime()).isNotNull();
        assertThat(response.getLoginTime()).isAfter(beforeCreation);
        assertThat(response.getLoginTime()).isBefore(afterCreation);
    }
}
