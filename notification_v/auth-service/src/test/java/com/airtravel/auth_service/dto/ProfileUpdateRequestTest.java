package com.airtravel.auth_service.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Comprehensive tests for ProfileUpdateRequest DTO to achieve 100% coverage
 */
@DisplayName("ProfileUpdateRequest Tests")
class ProfileUpdateRequestTest {

    private Validator validator;
    private ProfileUpdateRequest profileUpdateRequest;

    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
        profileUpdateRequest = new ProfileUpdateRequest();
    }

    @Test
    @DisplayName("Should create ProfileUpdateRequest with default constructor")
    void shouldCreateProfileUpdateRequestWithDefaultConstructor() {
        // When
        ProfileUpdateRequest request = new ProfileUpdateRequest();

        // Then
        assertThat(request).isNotNull();
        assertThat(request.getFirstName()).isNull();
        assertThat(request.getLastName()).isNull();
        assertThat(request.getPhone()).isNull();
    }

    @Test
    @DisplayName("Should create ProfileUpdateRequest with parameterized constructor")
    void shouldCreateProfileUpdateRequestWithParameterizedConstructor() {
        // Given
        String firstName = "John";
        String lastName = "Doe";
        String phone = "+1234567890";

        // When
        ProfileUpdateRequest request = new ProfileUpdateRequest(firstName, lastName, phone);

        // Then
        assertThat(request).isNotNull();
        assertThat(request.getFirstName()).isEqualTo(firstName);
        assertThat(request.getLastName()).isEqualTo(lastName);
        assertThat(request.getPhone()).isEqualTo(phone);
    }

    @Test
    @DisplayName("Should set and get first name correctly")
    void shouldSetAndGetFirstNameCorrectly() {
        // Given
        String firstName = "Jane";

        // When
        profileUpdateRequest.setFirstName(firstName);

        // Then
        assertThat(profileUpdateRequest.getFirstName()).isEqualTo(firstName);
    }

    @Test
    @DisplayName("Should set and get last name correctly")
    void shouldSetAndGetLastNameCorrectly() {
        // Given
        String lastName = "Smith";

        // When
        profileUpdateRequest.setLastName(lastName);

        // Then
        assertThat(profileUpdateRequest.getLastName()).isEqualTo(lastName);
    }

    @Test
    @DisplayName("Should set and get phone correctly")
    void shouldSetAndGetPhoneCorrectly() {
        // Given
        String phone = "+9876543210";

        // When
        profileUpdateRequest.setPhone(phone);

        // Then
        assertThat(profileUpdateRequest.getPhone()).isEqualTo(phone);
    }

    @Test
    @DisplayName("Should validate valid profile update request")
    void shouldValidateValidProfileUpdateRequest() {
        // Given
        profileUpdateRequest.setFirstName("ValidFirstName");
        profileUpdateRequest.setLastName("ValidLastName");
        profileUpdateRequest.setPhone("+1234567890");

        // When
        Set<ConstraintViolation<ProfileUpdateRequest>> violations = validator.validate(profileUpdateRequest);

        // Then
        assertThat(violations).isEmpty();
    }

    @Test
    @DisplayName("Should reject blank first name")
    void shouldRejectBlankFirstName() {
        // Given
        profileUpdateRequest.setFirstName("");
        profileUpdateRequest.setLastName("ValidLastName");
        profileUpdateRequest.setPhone("+1234567890");

        // When
        Set<ConstraintViolation<ProfileUpdateRequest>> violations = validator.validate(profileUpdateRequest);

        // Then
        assertThat(violations).isNotEmpty();
        boolean hasFirstNameRequiredError = violations.stream()
                .anyMatch(v -> v.getMessage().equals("First name is required"));
        assertTrue(hasFirstNameRequiredError);
    }

    @Test
    @DisplayName("Should reject null first name")
    void shouldRejectNullFirstName() {
        // Given
        profileUpdateRequest.setFirstName(null);
        profileUpdateRequest.setLastName("ValidLastName");
        profileUpdateRequest.setPhone("+1234567890");

        // When
        Set<ConstraintViolation<ProfileUpdateRequest>> violations = validator.validate(profileUpdateRequest);

        // Then
        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getMessage()).isEqualTo("First name is required");
    }

    @Test
    @DisplayName("Should reject first name that is too short")
    void shouldRejectFirstNameThatIsTooShort() {
        // Given
        profileUpdateRequest.setFirstName("A");
        profileUpdateRequest.setLastName("ValidLastName");
        profileUpdateRequest.setPhone("+1234567890");

        // When
        Set<ConstraintViolation<ProfileUpdateRequest>> violations = validator.validate(profileUpdateRequest);

        // Then
        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getMessage())
                .isEqualTo("First name must be between 2 and 50 characters");
    }

    @Test
    @DisplayName("Should reject first name that is too long")
    void shouldRejectFirstNameThatIsTooLong() {
        // Given
        profileUpdateRequest.setFirstName("A".repeat(51));
        profileUpdateRequest.setLastName("ValidLastName");
        profileUpdateRequest.setPhone("+1234567890");

        // When
        Set<ConstraintViolation<ProfileUpdateRequest>> violations = validator.validate(profileUpdateRequest);

        // Then
        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getMessage())
                .isEqualTo("First name must be between 2 and 50 characters");
    }

    @Test
    @DisplayName("Should reject blank last name")
    void shouldRejectBlankLastName() {
        // Given
        profileUpdateRequest.setFirstName("ValidFirstName");
        profileUpdateRequest.setLastName("");
        profileUpdateRequest.setPhone("+1234567890");

        // When
        Set<ConstraintViolation<ProfileUpdateRequest>> violations = validator.validate(profileUpdateRequest);

        // Then
        assertThat(violations).isNotEmpty();
        boolean hasLastNameRequiredError = violations.stream()
                .anyMatch(v -> v.getMessage().equals("Last name is required"));
        assertTrue(hasLastNameRequiredError);
    }

    @Test
    @DisplayName("Should reject null last name")
    void shouldRejectNullLastName() {
        // Given
        profileUpdateRequest.setFirstName("ValidFirstName");
        profileUpdateRequest.setLastName(null);
        profileUpdateRequest.setPhone("+1234567890");

        // When
        Set<ConstraintViolation<ProfileUpdateRequest>> violations = validator.validate(profileUpdateRequest);

        // Then
        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getMessage()).isEqualTo("Last name is required");
    }

    @Test
    @DisplayName("Should reject last name that is too short")
    void shouldRejectLastNameThatIsTooShort() {
        // Given
        profileUpdateRequest.setFirstName("ValidFirstName");
        profileUpdateRequest.setLastName("B");
        profileUpdateRequest.setPhone("+1234567890");

        // When
        Set<ConstraintViolation<ProfileUpdateRequest>> violations = validator.validate(profileUpdateRequest);

        // Then
        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getMessage())
                .isEqualTo("Last name must be between 2 and 50 characters");
    }

    @Test
    @DisplayName("Should reject last name that is too long")
    void shouldRejectLastNameThatIsTooLong() {
        // Given
        profileUpdateRequest.setFirstName("ValidFirstName");
        profileUpdateRequest.setLastName("B".repeat(51));
        profileUpdateRequest.setPhone("+1234567890");

        // When
        Set<ConstraintViolation<ProfileUpdateRequest>> violations = validator.validate(profileUpdateRequest);

        // Then
        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getMessage())
                .isEqualTo("Last name must be between 2 and 50 characters");
    }

    @Test
    @DisplayName("Should reject invalid phone number format")
    void shouldRejectInvalidPhoneNumberFormat() {
        // Given
        profileUpdateRequest.setFirstName("ValidFirstName");
        profileUpdateRequest.setLastName("ValidLastName");
        profileUpdateRequest.setPhone("invalid-phone");

        // When
        Set<ConstraintViolation<ProfileUpdateRequest>> violations = validator.validate(profileUpdateRequest);

        // Then
        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getMessage()).isEqualTo("Invalid phone number format");
    }

    @Test
    @DisplayName("Should accept null phone number")
    void shouldAcceptNullPhoneNumber() {
        // Given
        profileUpdateRequest.setFirstName("ValidFirstName");
        profileUpdateRequest.setLastName("ValidLastName");
        profileUpdateRequest.setPhone(null);

        // When
        Set<ConstraintViolation<ProfileUpdateRequest>> violations = validator.validate(profileUpdateRequest);

        // Then
        assertThat(violations).isEmpty();
    }

    @Test
    @DisplayName("Should handle valid phone number formats")
    void shouldHandleValidPhoneNumberFormats() {
        // Given valid phone formats
        String[] validPhones = {
                "+1234567890",
                "1234567890",
                "+123456789012345"
        };

        for (String validPhone : validPhones) {
            profileUpdateRequest.setFirstName("ValidFirstName");
            profileUpdateRequest.setLastName("ValidLastName");
            profileUpdateRequest.setPhone(validPhone);

            // When
            Set<ConstraintViolation<ProfileUpdateRequest>> violations = validator.validate(profileUpdateRequest);

            // Then
            assertThat(violations).isEmpty();
        }
    }

    @Test
    @DisplayName("Should handle null values correctly")
    void shouldHandleNullValuesCorrectly() {
        // When
        profileUpdateRequest.setFirstName(null);
        profileUpdateRequest.setLastName(null);
        profileUpdateRequest.setPhone(null);

        // Then
        assertThat(profileUpdateRequest.getFirstName()).isNull();
        assertThat(profileUpdateRequest.getLastName()).isNull();
        assertThat(profileUpdateRequest.getPhone()).isNull();
    }

    @Test
    @DisplayName("Should handle empty string values")
    void shouldHandleEmptyStringValues() {
        // When
        profileUpdateRequest.setFirstName("");
        profileUpdateRequest.setLastName("");
        profileUpdateRequest.setPhone("");

        // Then
        assertThat(profileUpdateRequest.getFirstName()).isEmpty();
        assertThat(profileUpdateRequest.getLastName()).isEmpty();
        assertThat(profileUpdateRequest.getPhone()).isEmpty();
    }

    @Test
    @DisplayName("Should handle special characters in names")
    void shouldHandleSpecialCharactersInNames() {
        // Given
        String specialFirstName = "José";
        String specialLastName = "O'Connor-Smith";

        // When
        profileUpdateRequest.setFirstName(specialFirstName);
        profileUpdateRequest.setLastName(specialLastName);

        // Then
        assertThat(profileUpdateRequest.getFirstName()).isEqualTo(specialFirstName);
        assertThat(profileUpdateRequest.getLastName()).isEqualTo(specialLastName);
    }

    @Test
    @DisplayName("Should handle boundary values for name length")
    void shouldHandleBoundaryValuesForNameLength() {
        // Given - minimum and maximum valid lengths
        String minFirstName = "AB"; // 2 characters
        String maxFirstName = "A".repeat(50); // 50 characters
        String minLastName = "CD"; // 2 characters
        String maxLastName = "B".repeat(50); // 50 characters

        // When
        profileUpdateRequest.setFirstName(minFirstName);
        profileUpdateRequest.setLastName(minLastName);

        // Then
        assertThat(profileUpdateRequest.getFirstName()).isEqualTo(minFirstName);
        assertThat(profileUpdateRequest.getLastName()).isEqualTo(minLastName);

        // When
        profileUpdateRequest.setFirstName(maxFirstName);
        profileUpdateRequest.setLastName(maxLastName);

        // Then
        assertThat(profileUpdateRequest.getFirstName()).isEqualTo(maxFirstName);
        assertThat(profileUpdateRequest.getLastName()).isEqualTo(maxLastName);
    }

    @Test
    @DisplayName("Should validate minimum valid name lengths")
    void shouldValidateMinimumValidNameLengths() {
        // Given
        profileUpdateRequest.setFirstName("AB");
        profileUpdateRequest.setLastName("CD");
        profileUpdateRequest.setPhone("+1234567890");

        // When
        Set<ConstraintViolation<ProfileUpdateRequest>> violations = validator.validate(profileUpdateRequest);

        // Then
        assertThat(violations).isEmpty();
    }

    @Test
    @DisplayName("Should validate maximum valid name lengths")
    void shouldValidateMaximumValidNameLengths() {
        // Given
        profileUpdateRequest.setFirstName("A".repeat(50));
        profileUpdateRequest.setLastName("B".repeat(50));
        profileUpdateRequest.setPhone("+1234567890");

        // When
        Set<ConstraintViolation<ProfileUpdateRequest>> violations = validator.validate(profileUpdateRequest);

        // Then
        assertThat(violations).isEmpty();
    }
}
