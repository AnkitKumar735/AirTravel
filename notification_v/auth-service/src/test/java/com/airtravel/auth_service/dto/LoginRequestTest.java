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
 * Comprehensive tests for LoginRequest DTO to achieve 100% coverage
 */
@DisplayName("LoginRequest Tests")
class LoginRequestTest {

    private Validator validator;
    private LoginRequest loginRequest;

    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
        loginRequest = new LoginRequest();
    }

    @Test
    @DisplayName("Should create LoginRequest with default constructor")
    void shouldCreateLoginRequestWithDefaultConstructor() {
        // When
        LoginRequest request = new LoginRequest();

        // Then
        assertThat(request).isNotNull();
        assertThat(request.getEmail()).isNull();
        assertThat(request.getPassword()).isNull();
    }

    @Test
    @DisplayName("Should create LoginRequest with parameterized constructor")
    void shouldCreateLoginRequestWithParameterizedConstructor() {
        // Given
        String email = "test@example.com";
        String password = "password123";

        // When
        LoginRequest request = new LoginRequest(email, password);

        // Then
        assertThat(request).isNotNull();
        assertThat(request.getEmail()).isEqualTo(email);
        assertThat(request.getPassword()).isEqualTo(password);
    }

    @Test
    @DisplayName("Should set and get email correctly")
    void shouldSetAndGetEmailCorrectly() {
        // Given
        String email = "user@test.com";

        // When
        loginRequest.setEmail(email);

        // Then
        assertThat(loginRequest.getEmail()).isEqualTo(email);
    }

    @Test
    @DisplayName("Should set and get password correctly")
    void shouldSetAndGetPasswordCorrectly() {
        // Given
        String password = "mySecretPassword";

        // When
        loginRequest.setPassword(password);

        // Then
        assertThat(loginRequest.getPassword()).isEqualTo(password);
    }

    @Test
    @DisplayName("Should handle null email")
    void shouldHandleNullEmail() {
        // When
        loginRequest.setEmail(null);

        // Then
        assertThat(loginRequest.getEmail()).isNull();
    }

    @Test
    @DisplayName("Should handle null password")
    void shouldHandleNullPassword() {
        // When
        loginRequest.setPassword(null);

        // Then
        assertThat(loginRequest.getPassword()).isNull();
    }

    @Test
    @DisplayName("Should handle empty email")
    void shouldHandleEmptyEmail() {
        // When
        loginRequest.setEmail("");

        // Then
        assertThat(loginRequest.getEmail()).isEmpty();
    }

    @Test
    @DisplayName("Should handle empty password")
    void shouldHandleEmptyPassword() {
        // When
        loginRequest.setPassword("");

        // Then
        assertThat(loginRequest.getPassword()).isEmpty();
    }

    @Test
    @DisplayName("Should validate valid login request")
    void shouldValidateValidLoginRequest() {
        // Given
        loginRequest.setEmail("valid@example.com");
        loginRequest.setPassword("validPassword123");

        // When
        Set<ConstraintViolation<LoginRequest>> violations = validator.validate(loginRequest);

        // Then
        assertThat(violations).isEmpty();
    }

    @Test
    @DisplayName("Should reject invalid email format")
    void shouldRejectInvalidEmailFormat() {
        // Given
        loginRequest.setEmail("invalid-email");
        loginRequest.setPassword("validPassword123");

        // When
        Set<ConstraintViolation<LoginRequest>> violations = validator.validate(loginRequest);

        // Then
        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getMessage()).isEqualTo("Invalid email format");
    }

    @Test
    @DisplayName("Should reject blank email")
    void shouldRejectBlankEmail() {
        // Given
        loginRequest.setEmail("");
        loginRequest.setPassword("validPassword123");

        // When
        Set<ConstraintViolation<LoginRequest>> violations = validator.validate(loginRequest);

        // Then
        assertThat(violations).isNotEmpty();
        boolean hasEmailRequiredError = violations.stream()
                .anyMatch(v -> v.getMessage().equals("Email is required"));
        assertTrue(hasEmailRequiredError);
    }

    @Test
    @DisplayName("Should reject blank password")
    void shouldRejectBlankPassword() {
        // Given
        loginRequest.setEmail("valid@example.com");
        loginRequest.setPassword("");

        // When
        Set<ConstraintViolation<LoginRequest>> violations = validator.validate(loginRequest);

        // Then
        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getMessage()).isEqualTo("Password is required");
    }

    @Test
    @DisplayName("Should reject null email")
    void shouldRejectNullEmail() {
        // Given
        loginRequest.setEmail(null);
        loginRequest.setPassword("validPassword123");

        // When
        Set<ConstraintViolation<LoginRequest>> violations = validator.validate(loginRequest);

        // Then
        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getMessage()).isEqualTo("Email is required");
    }

    @Test
    @DisplayName("Should reject null password")
    void shouldRejectNullPassword() {
        // Given
        loginRequest.setEmail("valid@example.com");
        loginRequest.setPassword(null);

        // When
        Set<ConstraintViolation<LoginRequest>> violations = validator.validate(loginRequest);

        // Then
        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getMessage()).isEqualTo("Password is required");
    }

    @Test
    @DisplayName("Should handle special characters in email")
    void shouldHandleSpecialCharactersInEmail() {
        // Given
        String emailWithSpecialChars = "test+user.name-123@sub-domain.co.uk";

        // When
        loginRequest.setEmail(emailWithSpecialChars);

        // Then
        assertThat(loginRequest.getEmail()).isEqualTo(emailWithSpecialChars);
    }

    @Test
    @DisplayName("Should handle special characters in password")
    void shouldHandleSpecialCharactersInPassword() {
        // Given
        String passwordWithSpecialChars = "P@ssw0rd!@#$%^&*()";

        // When
        loginRequest.setPassword(passwordWithSpecialChars);

        // Then
        assertThat(loginRequest.getPassword()).isEqualTo(passwordWithSpecialChars);
    }

    @Test
    @DisplayName("Should handle very long email")
    void shouldHandleVeryLongEmail() {
        // Given
        String longEmail = "a".repeat(100) + "@example.com";

        // When
        loginRequest.setEmail(longEmail);

        // Then
        assertThat(loginRequest.getEmail()).isEqualTo(longEmail);
    }

    @Test
    @DisplayName("Should handle very long password")
    void shouldHandleVeryLongPassword() {
        // Given
        String longPassword = "P@ssw0rd" + "a".repeat(100);

        // When
        loginRequest.setPassword(longPassword);

        // Then
        assertThat(loginRequest.getPassword()).isEqualTo(longPassword);
    }
}
