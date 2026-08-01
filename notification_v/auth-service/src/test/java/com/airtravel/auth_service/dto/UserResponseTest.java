package com.airtravel.auth_service.dto;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.*;

/**
 * Comprehensive tests for UserResponse DTO to achieve 100% coverage
 */
@DisplayName("UserResponse Tests")
class UserResponseTest {

    private UserResponse userResponse;

    @BeforeEach
    void setUp() {
        userResponse = new UserResponse();
    }

    @Test
    @DisplayName("Should create UserResponse with default constructor")
    void shouldCreateUserResponseWithDefaultConstructor() {
        // When
        UserResponse response = new UserResponse();

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getUserId()).isNull();
        assertThat(response.getEmail()).isNull();
        assertThat(response.getFirstName()).isNull();
        assertThat(response.getLastName()).isNull();
        assertThat(response.getPhone()).isNull();
        assertThat(response.getRole()).isNull();
        assertThat(response.getStatus()).isNull();
        assertThat(response.getCreatedAt()).isNull();
        assertThat(response.getUpdatedAt()).isNull();
    }

    @Test
    @DisplayName("Should create UserResponse with parameterized constructor")
    void shouldCreateUserResponseWithParameterizedConstructor() {
        // Given
        Long userId = 123L;
        String email = "test@example.com";
        String firstName = "John";
        String lastName = "Doe";
        String phone = "+1234567890";
        String role = "PASSENGER";
        String status = "ACTIVE";
        LocalDateTime createdAt = LocalDateTime.of(2023, 10, 5, 10, 0, 0);
        LocalDateTime updatedAt = LocalDateTime.of(2023, 10, 5, 15, 30, 0);

        // When
        UserResponse response = new UserResponse(userId, email, firstName, lastName,
                phone, role, status, createdAt, updatedAt);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getUserId()).isEqualTo(userId);
        assertThat(response.getEmail()).isEqualTo(email);
        assertThat(response.getFirstName()).isEqualTo(firstName);
        assertThat(response.getLastName()).isEqualTo(lastName);
        assertThat(response.getPhone()).isEqualTo(phone);
        assertThat(response.getRole()).isEqualTo(role);
        assertThat(response.getStatus()).isEqualTo(status);
        assertThat(response.getCreatedAt()).isEqualTo(createdAt);
        assertThat(response.getUpdatedAt()).isEqualTo(updatedAt);
    }

    @Test
    @DisplayName("Should set and get user id correctly")
    void shouldSetAndGetUserIdCorrectly() {
        // Given
        Long userId = 456L;

        // When
        userResponse.setUserId(userId);

        // Then
        assertThat(userResponse.getUserId()).isEqualTo(userId);
    }

    @Test
    @DisplayName("Should set and get email correctly")
    void shouldSetAndGetEmailCorrectly() {
        // Given
        String email = "user@example.com";

        // When
        userResponse.setEmail(email);

        // Then
        assertThat(userResponse.getEmail()).isEqualTo(email);
    }

    @Test
    @DisplayName("Should set and get first name correctly")
    void shouldSetAndGetFirstNameCorrectly() {
        // Given
        String firstName = "Jane";

        // When
        userResponse.setFirstName(firstName);

        // Then
        assertThat(userResponse.getFirstName()).isEqualTo(firstName);
    }

    @Test
    @DisplayName("Should set and get last name correctly")
    void shouldSetAndGetLastNameCorrectly() {
        // Given
        String lastName = "Smith";

        // When
        userResponse.setLastName(lastName);

        // Then
        assertThat(userResponse.getLastName()).isEqualTo(lastName);
    }

    @Test
    @DisplayName("Should set and get phone correctly")
    void shouldSetAndGetPhoneCorrectly() {
        // Given
        String phone = "+9876543210";

        // When
        userResponse.setPhone(phone);

        // Then
        assertThat(userResponse.getPhone()).isEqualTo(phone);
    }

    @Test
    @DisplayName("Should set and get role correctly")
    void shouldSetAndGetRoleCorrectly() {
        // Given
        String role = "ADMIN";

        // When
        userResponse.setRole(role);

        // Then
        assertThat(userResponse.getRole()).isEqualTo(role);
    }

    @Test
    @DisplayName("Should set and get status correctly")
    void shouldSetAndGetStatusCorrectly() {
        // Given
        String status = "INACTIVE";

        // When
        userResponse.setStatus(status);

        // Then
        assertThat(userResponse.getStatus()).isEqualTo(status);
    }

    @Test
    @DisplayName("Should set and get created at correctly")
    void shouldSetAndGetCreatedAtCorrectly() {
        // Given
        LocalDateTime createdAt = LocalDateTime.of(2023, 5, 15, 12, 30, 45);

        // When
        userResponse.setCreatedAt(createdAt);

        // Then
        assertThat(userResponse.getCreatedAt()).isEqualTo(createdAt);
    }

    @Test
    @DisplayName("Should set and get updated at correctly")
    void shouldSetAndGetUpdatedAtCorrectly() {
        // Given
        LocalDateTime updatedAt = LocalDateTime.of(2023, 6, 20, 16, 45, 30);

        // When
        userResponse.setUpdatedAt(updatedAt);

        // Then
        assertThat(userResponse.getUpdatedAt()).isEqualTo(updatedAt);
    }

    @Test
    @DisplayName("Should handle null values correctly")
    void shouldHandleNullValuesCorrectly() {
        // When
        userResponse.setUserId(null);
        userResponse.setEmail(null);
        userResponse.setFirstName(null);
        userResponse.setLastName(null);
        userResponse.setPhone(null);
        userResponse.setRole(null);
        userResponse.setStatus(null);
        userResponse.setCreatedAt(null);
        userResponse.setUpdatedAt(null);

        // Then
        assertThat(userResponse.getUserId()).isNull();
        assertThat(userResponse.getEmail()).isNull();
        assertThat(userResponse.getFirstName()).isNull();
        assertThat(userResponse.getLastName()).isNull();
        assertThat(userResponse.getPhone()).isNull();
        assertThat(userResponse.getRole()).isNull();
        assertThat(userResponse.getStatus()).isNull();
        assertThat(userResponse.getCreatedAt()).isNull();
        assertThat(userResponse.getUpdatedAt()).isNull();
    }

    @Test
    @DisplayName("Should handle empty string values")
    void shouldHandleEmptyStringValues() {
        // When
        userResponse.setEmail("");
        userResponse.setFirstName("");
        userResponse.setLastName("");
        userResponse.setPhone("");
        userResponse.setRole("");
        userResponse.setStatus("");

        // Then
        assertThat(userResponse.getEmail()).isEmpty();
        assertThat(userResponse.getFirstName()).isEmpty();
        assertThat(userResponse.getLastName()).isEmpty();
        assertThat(userResponse.getPhone()).isEmpty();
        assertThat(userResponse.getRole()).isEmpty();
        assertThat(userResponse.getStatus()).isEmpty();
    }

    @Test
    @DisplayName("Should handle special characters in string fields")
    void shouldHandleSpecialCharactersInStringFields() {
        // Given
        String specialEmail = "test+user@sub-domain.co.uk";
        String specialFirstName = "José";
        String specialLastName = "O'Connor-Smith";
        String specialPhone = "+1-800-555-0199";

        // When
        userResponse.setEmail(specialEmail);
        userResponse.setFirstName(specialFirstName);
        userResponse.setLastName(specialLastName);
        userResponse.setPhone(specialPhone);

        // Then
        assertThat(userResponse.getEmail()).isEqualTo(specialEmail);
        assertThat(userResponse.getFirstName()).isEqualTo(specialFirstName);
        assertThat(userResponse.getLastName()).isEqualTo(specialLastName);
        assertThat(userResponse.getPhone()).isEqualTo(specialPhone);
    }

    @Test
    @DisplayName("Should handle edge case user id values")
    void shouldHandleEdgeCaseUserIdValues() {
        // Given
        Long maxUserId = Long.MAX_VALUE;
        Long minUserId = Long.MIN_VALUE;
        Long zeroUserId = 0L;

        // When & Then
        userResponse.setUserId(maxUserId);
        assertThat(userResponse.getUserId()).isEqualTo(maxUserId);

        userResponse.setUserId(minUserId);
        assertThat(userResponse.getUserId()).isEqualTo(minUserId);

        userResponse.setUserId(zeroUserId);
        assertThat(userResponse.getUserId()).isEqualTo(zeroUserId);
    }

    @Test
    @DisplayName("Should handle different date time values")
    void shouldHandleDifferentDateTimeValues() {
        // Given
        LocalDateTime pastDate = LocalDateTime.of(2020, 1, 1, 0, 0, 0);
        LocalDateTime futureDate = LocalDateTime.of(2030, 12, 31, 23, 59, 59);
        LocalDateTime now = LocalDateTime.now();

        // When & Then - createdAt
        userResponse.setCreatedAt(pastDate);
        assertThat(userResponse.getCreatedAt()).isEqualTo(pastDate);

        userResponse.setCreatedAt(futureDate);
        assertThat(userResponse.getCreatedAt()).isEqualTo(futureDate);

        userResponse.setCreatedAt(now);
        assertThat(userResponse.getCreatedAt()).isEqualTo(now);

        // When & Then - updatedAt
        userResponse.setUpdatedAt(pastDate);
        assertThat(userResponse.getUpdatedAt()).isEqualTo(pastDate);

        userResponse.setUpdatedAt(futureDate);
        assertThat(userResponse.getUpdatedAt()).isEqualTo(futureDate);

        userResponse.setUpdatedAt(now);
        assertThat(userResponse.getUpdatedAt()).isEqualTo(now);
    }

    @Test
    @DisplayName("Should handle very long string values")
    void shouldHandleVeryLongStringValues() {
        // Given
        String longEmail = "a".repeat(100) + "@example.com";
        String longFirstName = "VeryLongFirstName".repeat(10);
        String longLastName = "VeryLongLastName".repeat(10);

        // When
        userResponse.setEmail(longEmail);
        userResponse.setFirstName(longFirstName);
        userResponse.setLastName(longLastName);

        // Then
        assertThat(userResponse.getEmail()).isEqualTo(longEmail);
        assertThat(userResponse.getFirstName()).isEqualTo(longFirstName);
        assertThat(userResponse.getLastName()).isEqualTo(longLastName);
    }

    @Test
    @DisplayName("Should handle all role values")
    void shouldHandleAllRoleValues() {
        // Given & When & Then
        userResponse.setRole("ADMIN");
        assertThat(userResponse.getRole()).isEqualTo("ADMIN");

        userResponse.setRole("PASSENGER");
        assertThat(userResponse.getRole()).isEqualTo("PASSENGER");

        userResponse.setRole("CUSTOM_ROLE");
        assertThat(userResponse.getRole()).isEqualTo("CUSTOM_ROLE");
    }

    @Test
    @DisplayName("Should handle all status values")
    void shouldHandleAllStatusValues() {
        // Given & When & Then
        userResponse.setStatus("ACTIVE");
        assertThat(userResponse.getStatus()).isEqualTo("ACTIVE");

        userResponse.setStatus("INACTIVE");
        assertThat(userResponse.getStatus()).isEqualTo("INACTIVE");

        userResponse.setStatus("SUSPENDED");
        assertThat(userResponse.getStatus()).isEqualTo("SUSPENDED");
    }

    @Test
    @DisplayName("Should handle timestamp relationships")
    void shouldHandleTimestampRelationships() {
        // Given
        LocalDateTime createdTime = LocalDateTime.of(2023, 1, 1, 10, 0, 0);
        LocalDateTime updatedTime = LocalDateTime.of(2023, 6, 1, 15, 30, 0);

        // When
        userResponse.setCreatedAt(createdTime);
        userResponse.setUpdatedAt(updatedTime);

        // Then
        assertThat(userResponse.getCreatedAt()).isEqualTo(createdTime);
        assertThat(userResponse.getUpdatedAt()).isEqualTo(updatedTime);
        assertThat(userResponse.getUpdatedAt()).isAfter(userResponse.getCreatedAt());
    }

    @Test
    @DisplayName("Should handle same created and updated timestamps")
    void shouldHandleSameCreatedAndUpdatedTimestamps() {
        // Given
        LocalDateTime sameTime = LocalDateTime.of(2023, 5, 15, 12, 30, 0);

        // When
        userResponse.setCreatedAt(sameTime);
        userResponse.setUpdatedAt(sameTime);

        // Then
        assertThat(userResponse.getCreatedAt()).isEqualTo(sameTime);
        assertThat(userResponse.getUpdatedAt()).isEqualTo(sameTime);
        assertThat(userResponse.getCreatedAt()).isEqualTo(userResponse.getUpdatedAt());
    }
}
