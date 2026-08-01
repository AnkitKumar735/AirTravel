package com.airtravel.auth_service.dto;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.*;

/**
 * Comprehensive tests for ProfileResponse DTO to achieve 100% coverage
 */
@DisplayName("ProfileResponse Tests")
class ProfileResponseTest {

    private ProfileResponse profileResponse;

    @BeforeEach
    void setUp() {
        profileResponse = new ProfileResponse();
    }

    @Test
    @DisplayName("Should create ProfileResponse with default constructor")
    void shouldCreateProfileResponseWithDefaultConstructor() {
        // When
        ProfileResponse response = new ProfileResponse();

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
    }

    @Test
    @DisplayName("Should create ProfileResponse with parameterized constructor")
    void shouldCreateProfileResponseWithParameterizedConstructor() {
        // Given
        Long userId = 123L;
        String email = "test@example.com";
        String firstName = "John";
        String lastName = "Doe";
        String phone = "+1234567890";
        String role = "PASSENGER";
        String status = "ACTIVE";
        LocalDateTime createdAt = LocalDateTime.of(2023, 10, 5, 10, 0, 0);

        // When
        ProfileResponse response = new ProfileResponse(userId, email, firstName, lastName,
                phone, role, status, createdAt);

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
    }

    @Test
    @DisplayName("Should set and get user id correctly")
    void shouldSetAndGetUserIdCorrectly() {
        // Given
        Long userId = 456L;

        // When
        profileResponse.setUserId(userId);

        // Then
        assertThat(profileResponse.getUserId()).isEqualTo(userId);
    }

    @Test
    @DisplayName("Should set and get email correctly")
    void shouldSetAndGetEmailCorrectly() {
        // Given
        String email = "user@example.com";

        // When
        profileResponse.setEmail(email);

        // Then
        assertThat(profileResponse.getEmail()).isEqualTo(email);
    }

    @Test
    @DisplayName("Should set and get first name correctly")
    void shouldSetAndGetFirstNameCorrectly() {
        // Given
        String firstName = "Jane";

        // When
        profileResponse.setFirstName(firstName);

        // Then
        assertThat(profileResponse.getFirstName()).isEqualTo(firstName);
    }

    @Test
    @DisplayName("Should set and get last name correctly")
    void shouldSetAndGetLastNameCorrectly() {
        // Given
        String lastName = "Smith";

        // When
        profileResponse.setLastName(lastName);

        // Then
        assertThat(profileResponse.getLastName()).isEqualTo(lastName);
    }

    @Test
    @DisplayName("Should set and get phone correctly")
    void shouldSetAndGetPhoneCorrectly() {
        // Given
        String phone = "+9876543210";

        // When
        profileResponse.setPhone(phone);

        // Then
        assertThat(profileResponse.getPhone()).isEqualTo(phone);
    }

    @Test
    @DisplayName("Should set and get role correctly")
    void shouldSetAndGetRoleCorrectly() {
        // Given
        String role = "ADMIN";

        // When
        profileResponse.setRole(role);

        // Then
        assertThat(profileResponse.getRole()).isEqualTo(role);
    }

    @Test
    @DisplayName("Should set and get status correctly")
    void shouldSetAndGetStatusCorrectly() {
        // Given
        String status = "INACTIVE";

        // When
        profileResponse.setStatus(status);

        // Then
        assertThat(profileResponse.getStatus()).isEqualTo(status);
    }

    @Test
    @DisplayName("Should set and get created at correctly")
    void shouldSetAndGetCreatedAtCorrectly() {
        // Given
        LocalDateTime createdAt = LocalDateTime.of(2023, 5, 15, 12, 30, 45);

        // When
        profileResponse.setCreatedAt(createdAt);

        // Then
        assertThat(profileResponse.getCreatedAt()).isEqualTo(createdAt);
    }

    @Test
    @DisplayName("Should handle null values correctly")
    void shouldHandleNullValuesCorrectly() {
        // When
        profileResponse.setUserId(null);
        profileResponse.setEmail(null);
        profileResponse.setFirstName(null);
        profileResponse.setLastName(null);
        profileResponse.setPhone(null);
        profileResponse.setRole(null);
        profileResponse.setStatus(null);
        profileResponse.setCreatedAt(null);

        // Then
        assertThat(profileResponse.getUserId()).isNull();
        assertThat(profileResponse.getEmail()).isNull();
        assertThat(profileResponse.getFirstName()).isNull();
        assertThat(profileResponse.getLastName()).isNull();
        assertThat(profileResponse.getPhone()).isNull();
        assertThat(profileResponse.getRole()).isNull();
        assertThat(profileResponse.getStatus()).isNull();
        assertThat(profileResponse.getCreatedAt()).isNull();
    }

    @Test
    @DisplayName("Should handle empty string values")
    void shouldHandleEmptyStringValues() {
        // When
        profileResponse.setEmail("");
        profileResponse.setFirstName("");
        profileResponse.setLastName("");
        profileResponse.setPhone("");
        profileResponse.setRole("");
        profileResponse.setStatus("");

        // Then
        assertThat(profileResponse.getEmail()).isEmpty();
        assertThat(profileResponse.getFirstName()).isEmpty();
        assertThat(profileResponse.getLastName()).isEmpty();
        assertThat(profileResponse.getPhone()).isEmpty();
        assertThat(profileResponse.getRole()).isEmpty();
        assertThat(profileResponse.getStatus()).isEmpty();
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
        profileResponse.setEmail(specialEmail);
        profileResponse.setFirstName(specialFirstName);
        profileResponse.setLastName(specialLastName);
        profileResponse.setPhone(specialPhone);

        // Then
        assertThat(profileResponse.getEmail()).isEqualTo(specialEmail);
        assertThat(profileResponse.getFirstName()).isEqualTo(specialFirstName);
        assertThat(profileResponse.getLastName()).isEqualTo(specialLastName);
        assertThat(profileResponse.getPhone()).isEqualTo(specialPhone);
    }

    @Test
    @DisplayName("Should handle edge case user id values")
    void shouldHandleEdgeCaseUserIdValues() {
        // Given
        Long maxUserId = Long.MAX_VALUE;
        Long minUserId = Long.MIN_VALUE;
        Long zeroUserId = 0L;

        // When & Then
        profileResponse.setUserId(maxUserId);
        assertThat(profileResponse.getUserId()).isEqualTo(maxUserId);

        profileResponse.setUserId(minUserId);
        assertThat(profileResponse.getUserId()).isEqualTo(minUserId);

        profileResponse.setUserId(zeroUserId);
        assertThat(profileResponse.getUserId()).isEqualTo(zeroUserId);
    }

    @Test
    @DisplayName("Should handle different date time values")
    void shouldHandleDifferentDateTimeValues() {
        // Given
        LocalDateTime pastDate = LocalDateTime.of(2020, 1, 1, 0, 0, 0);
        LocalDateTime futureDate = LocalDateTime.of(2030, 12, 31, 23, 59, 59);
        LocalDateTime now = LocalDateTime.now();

        // When & Then
        profileResponse.setCreatedAt(pastDate);
        assertThat(profileResponse.getCreatedAt()).isEqualTo(pastDate);

        profileResponse.setCreatedAt(futureDate);
        assertThat(profileResponse.getCreatedAt()).isEqualTo(futureDate);

        profileResponse.setCreatedAt(now);
        assertThat(profileResponse.getCreatedAt()).isEqualTo(now);
    }

    @Test
    @DisplayName("Should handle very long string values")
    void shouldHandleVeryLongStringValues() {
        // Given
        String longEmail = "a".repeat(100) + "@example.com";
        String longFirstName = "VeryLongFirstName".repeat(10);
        String longLastName = "VeryLongLastName".repeat(10);

        // When
        profileResponse.setEmail(longEmail);
        profileResponse.setFirstName(longFirstName);
        profileResponse.setLastName(longLastName);

        // Then
        assertThat(profileResponse.getEmail()).isEqualTo(longEmail);
        assertThat(profileResponse.getFirstName()).isEqualTo(longFirstName);
        assertThat(profileResponse.getLastName()).isEqualTo(longLastName);
    }

    @Test
    @DisplayName("Should handle all role values")
    void shouldHandleAllRoleValues() {
        // Given & When & Then
        profileResponse.setRole("ADMIN");
        assertThat(profileResponse.getRole()).isEqualTo("ADMIN");

        profileResponse.setRole("PASSENGER");
        assertThat(profileResponse.getRole()).isEqualTo("PASSENGER");

        profileResponse.setRole("CUSTOM_ROLE");
        assertThat(profileResponse.getRole()).isEqualTo("CUSTOM_ROLE");
    }

    @Test
    @DisplayName("Should handle all status values")
    void shouldHandleAllStatusValues() {
        // Given & When & Then
        profileResponse.setStatus("ACTIVE");
        assertThat(profileResponse.getStatus()).isEqualTo("ACTIVE");

        profileResponse.setStatus("INACTIVE");
        assertThat(profileResponse.getStatus()).isEqualTo("INACTIVE");

        profileResponse.setStatus("SUSPENDED");
        assertThat(profileResponse.getStatus()).isEqualTo("SUSPENDED");
    }
}
