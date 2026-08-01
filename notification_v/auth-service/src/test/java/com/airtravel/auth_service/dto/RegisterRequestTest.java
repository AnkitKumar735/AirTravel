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
 * Comprehensive tests for RegisterRequest DTO to achieve 100% coverage
 */
@DisplayName("RegisterRequest Tests")
class RegisterRequestTest {

    private Validator validator;
    private RegisterRequest registerRequest;

    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
        registerRequest = new RegisterRequest();
    }

    @Test
    @DisplayName("Should create RegisterRequest with default constructor")
    void shouldCreateRegisterRequestWithDefaultConstructor() {
        // When
        RegisterRequest request = new RegisterRequest();

        // Then
        assertThat(request).isNotNull();
        assertThat(request.getEmail()).isNull();
        assertThat(request.getPassword()).isNull();
        assertThat(request.getFirstName()).isNull();
        assertThat(request.getLastName()).isNull();
        assertThat(request.getPhone()).isNull();
        assertThat(request.getRole()).isNull();
    }

    @Test
    @DisplayName("Should create RegisterRequest with parameterized constructor")
    void shouldCreateRegisterRequestWithParameterizedConstructor() {
        // Given
        String email = "test@example.com";
        String password = "P@ssw0rd123";
        String firstName = "John";
        String lastName = "Doe";
        String phone = "+1234567890";
        String role = "PASSENGER";

        // When
        RegisterRequest request = new RegisterRequest(email, password, firstName, lastName, phone, role);

        // Then
        assertThat(request).isNotNull();
        assertThat(request.getEmail()).isEqualTo(email);
        assertThat(request.getPassword()).isEqualTo(password);
        assertThat(request.getFirstName()).isEqualTo(firstName);
        assertThat(request.getLastName()).isEqualTo(lastName);
        assertThat(request.getPhone()).isEqualTo(phone);
        assertThat(request.getRole()).isEqualTo(role);
    }

    @Test
    @DisplayName("Should set and get all fields correctly")
    void shouldSetAndGetAllFieldsCorrectly() {
        // Given
        String email = "user@test.com";
        String password = "SecureP@ss123";
        String firstName = "Jane";
        String lastName = "Smith";
        String phone = "+9876543210";
        String role = "ADMIN";

        // When
        registerRequest.setEmail(email);
        registerRequest.setPassword(password);
        registerRequest.setFirstName(firstName);
        registerRequest.setLastName(lastName);
        registerRequest.setPhone(phone);
        registerRequest.setRole(role);

        // Then
        assertThat(registerRequest.getEmail()).isEqualTo(email);
        assertThat(registerRequest.getPassword()).isEqualTo(password);
        assertThat(registerRequest.getFirstName()).isEqualTo(firstName);
        assertThat(registerRequest.getLastName()).isEqualTo(lastName);
        assertThat(registerRequest.getPhone()).isEqualTo(phone);
        assertThat(registerRequest.getRole()).isEqualTo(role);
    }

    @Test
    @DisplayName("Should validate valid register request")
    void shouldValidateValidRegisterRequest() {
        // Given
        registerRequest.setEmail("valid@example.com");
        registerRequest.setPassword("ValidP@ss123");
        registerRequest.setFirstName("ValidFirst");
        registerRequest.setLastName("ValidLast");
        registerRequest.setPhone("+1234567890");
        registerRequest.setRole("PASSENGER");

        // When
        Set<ConstraintViolation<RegisterRequest>> violations = validator.validate(registerRequest);

        // Then
        assertThat(violations).isEmpty();
    }

    @Test
    @DisplayName("Should reject invalid email format")
    void shouldRejectInvalidEmailFormat() {
        // Given
        registerRequest.setEmail("invalid-email");
        registerRequest.setPassword("ValidP@ss123");
        registerRequest.setFirstName("ValidFirst");
        registerRequest.setLastName("ValidLast");
        registerRequest.setPhone("+1234567890");
        registerRequest.setRole("PASSENGER");

        // When
        Set<ConstraintViolation<RegisterRequest>> violations = validator.validate(registerRequest);

        // Then
        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getMessage()).isEqualTo("Invalid email format");
    }

    @Test
    @DisplayName("Should reject blank email")
    void shouldRejectBlankEmail() {
        // Given
        registerRequest.setEmail("");
        registerRequest.setPassword("ValidP@ss123");
        registerRequest.setFirstName("ValidFirst");
        registerRequest.setLastName("ValidLast");
        registerRequest.setPhone("+1234567890");
        registerRequest.setRole("PASSENGER");

        // When
        Set<ConstraintViolation<RegisterRequest>> violations = validator.validate(registerRequest);

        // Then
        assertThat(violations).isNotEmpty();
        boolean hasEmailRequiredError = violations.stream()
                .anyMatch(v -> v.getMessage().equals("Email is required"));
        assertTrue(hasEmailRequiredError);
    }

    @Test
    @DisplayName("Should reject null email")
    void shouldRejectNullEmail() {
        // Given
        registerRequest.setEmail(null);
        registerRequest.setPassword("ValidP@ss123");
        registerRequest.setFirstName("ValidFirst");
        registerRequest.setLastName("ValidLast");
        registerRequest.setPhone("+1234567890");
        registerRequest.setRole("PASSENGER");

        // When
        Set<ConstraintViolation<RegisterRequest>> violations = validator.validate(registerRequest);

        // Then
        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getMessage()).isEqualTo("Email is required");
    }

    @Test
    @DisplayName("Should reject password that is too short")
    void shouldRejectPasswordThatIsTooShort() {
        // Given
        registerRequest.setEmail("valid@example.com");
        registerRequest.setPassword("Short1!");
        registerRequest.setFirstName("ValidFirst");
        registerRequest.setLastName("ValidLast");
        registerRequest.setPhone("+1234567890");
        registerRequest.setRole("PASSENGER");

        // When
        Set<ConstraintViolation<RegisterRequest>> violations = validator.validate(registerRequest);

        // Then
        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getMessage())
                .isEqualTo("Password must be at least 8 characters");
    }

    @Test
    @DisplayName("Should reject password without uppercase letter")
    void shouldRejectPasswordWithoutUppercaseLetter() {
        // Given
        registerRequest.setEmail("valid@example.com");
        registerRequest.setPassword("lowercase123!");
        registerRequest.setFirstName("ValidFirst");
        registerRequest.setLastName("ValidLast");
        registerRequest.setPhone("+1234567890");
        registerRequest.setRole("PASSENGER");

        // When
        Set<ConstraintViolation<RegisterRequest>> violations = validator.validate(registerRequest);

        // Then
        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getMessage())
                .isEqualTo("Password must contain uppercase, lowercase, digit and special character");
    }

    @Test
    @DisplayName("Should reject password without lowercase letter")
    void shouldRejectPasswordWithoutLowercaseLetter() {
        // Given
        registerRequest.setEmail("valid@example.com");
        registerRequest.setPassword("UPPERCASE123!");
        registerRequest.setFirstName("ValidFirst");
        registerRequest.setLastName("ValidLast");
        registerRequest.setPhone("+1234567890");
        registerRequest.setRole("PASSENGER");

        // When
        Set<ConstraintViolation<RegisterRequest>> violations = validator.validate(registerRequest);

        // Then
        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getMessage())
                .isEqualTo("Password must contain uppercase, lowercase, digit and special character");
    }

    @Test
    @DisplayName("Should reject password without digit")
    void shouldRejectPasswordWithoutDigit() {
        // Given
        registerRequest.setEmail("valid@example.com");
        registerRequest.setPassword("ValidPassword!");
        registerRequest.setFirstName("ValidFirst");
        registerRequest.setLastName("ValidLast");
        registerRequest.setPhone("+1234567890");
        registerRequest.setRole("PASSENGER");

        // When
        Set<ConstraintViolation<RegisterRequest>> violations = validator.validate(registerRequest);

        // Then
        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getMessage())
                .isEqualTo("Password must contain uppercase, lowercase, digit and special character");
    }

    @Test
    @DisplayName("Should reject password without special character")
    void shouldRejectPasswordWithoutSpecialCharacter() {
        // Given
        registerRequest.setEmail("valid@example.com");
        registerRequest.setPassword("ValidPassword123");
        registerRequest.setFirstName("ValidFirst");
        registerRequest.setLastName("ValidLast");
        registerRequest.setPhone("+1234567890");
        registerRequest.setRole("PASSENGER");

        // When
        Set<ConstraintViolation<RegisterRequest>> violations = validator.validate(registerRequest);

        // Then
        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getMessage())
                .isEqualTo("Password must contain uppercase, lowercase, digit and special character");
    }

    @Test
    @DisplayName("Should reject invalid role")
    void shouldRejectInvalidRole() {
        // Given
        registerRequest.setEmail("valid@example.com");
        registerRequest.setPassword("ValidP@ss123");
        registerRequest.setFirstName("ValidFirst");
        registerRequest.setLastName("ValidLast");
        registerRequest.setPhone("+1234567890");
        registerRequest.setRole("INVALID_ROLE");

        // When
        Set<ConstraintViolation<RegisterRequest>> violations = validator.validate(registerRequest);

        // Then
        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getMessage())
                .isEqualTo("Role must be either ADMIN or PASSENGER");
    }

    @Test
    @DisplayName("Should accept ADMIN role")
    void shouldAcceptAdminRole() {
        // Given
        registerRequest.setEmail("admin@example.com");
        registerRequest.setPassword("AdminP@ss123");
        registerRequest.setFirstName("Admin");
        registerRequest.setLastName("User");
        registerRequest.setPhone("+1234567890");
        registerRequest.setRole("ADMIN");

        // When
        Set<ConstraintViolation<RegisterRequest>> violations = validator.validate(registerRequest);

        // Then
        assertThat(violations).isEmpty();
    }

    @Test
    @DisplayName("Should accept PASSENGER role")
    void shouldAcceptPassengerRole() {
        // Given
        registerRequest.setEmail("passenger@example.com");
        registerRequest.setPassword("PassengerP@ss123");
        registerRequest.setFirstName("Passenger");
        registerRequest.setLastName("User");
        registerRequest.setPhone("+1234567890");
        registerRequest.setRole("PASSENGER");

        // When
        Set<ConstraintViolation<RegisterRequest>> violations = validator.validate(registerRequest);

        // Then
        assertThat(violations).isEmpty();
    }

    @Test
    @DisplayName("Should reject invalid phone number format")
    void shouldRejectInvalidPhoneNumberFormat() {
        // Given
        registerRequest.setEmail("valid@example.com");
        registerRequest.setPassword("ValidP@ss123");
        registerRequest.setFirstName("ValidFirst");
        registerRequest.setLastName("ValidLast");
        registerRequest.setPhone("invalid-phone");
        registerRequest.setRole("PASSENGER");

        // When
        Set<ConstraintViolation<RegisterRequest>> violations = validator.validate(registerRequest);

        // Then
        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getMessage()).isEqualTo("Invalid phone number format");
    }

    @Test
    @DisplayName("Should handle null values correctly")
    void shouldHandleNullValuesCorrectly() {
        // When
        registerRequest.setEmail(null);
        registerRequest.setPassword(null);
        registerRequest.setFirstName(null);
        registerRequest.setLastName(null);
        registerRequest.setPhone(null);
        registerRequest.setRole(null);

        // Then
        assertThat(registerRequest.getEmail()).isNull();
        assertThat(registerRequest.getPassword()).isNull();
        assertThat(registerRequest.getFirstName()).isNull();
        assertThat(registerRequest.getLastName()).isNull();
        assertThat(registerRequest.getPhone()).isNull();
        assertThat(registerRequest.getRole()).isNull();
    }

    @Test
    @DisplayName("Should handle empty string values")
    void shouldHandleEmptyStringValues() {
        // When
        registerRequest.setEmail("");
        registerRequest.setPassword("");
        registerRequest.setFirstName("");
        registerRequest.setLastName("");
        registerRequest.setPhone("");
        registerRequest.setRole("");

        // Then
        assertThat(registerRequest.getEmail()).isEmpty();
        assertThat(registerRequest.getPassword()).isEmpty();
        assertThat(registerRequest.getFirstName()).isEmpty();
        assertThat(registerRequest.getLastName()).isEmpty();
        assertThat(registerRequest.getPhone()).isEmpty();
        assertThat(registerRequest.getRole()).isEmpty();
    }

    @Test
    @DisplayName("Should handle special characters in string fields")
    void shouldHandleSpecialCharactersInStringFields() {
        // Given
        String specialEmail = "test+user@sub-domain.co.uk";
        String specialFirstName = "José";
        String specialLastName = "O'Connor-Smith";

        // When
        registerRequest.setEmail(specialEmail);
        registerRequest.setFirstName(specialFirstName);
        registerRequest.setLastName(specialLastName);

        // Then
        assertThat(registerRequest.getEmail()).isEqualTo(specialEmail);
        assertThat(registerRequest.getFirstName()).isEqualTo(specialFirstName);
        assertThat(registerRequest.getLastName()).isEqualTo(specialLastName);
    }

    @Test
    @DisplayName("Should validate boundary name lengths")
    void shouldValidateBoundaryNameLengths() {
        // Given - minimum and maximum valid lengths
        registerRequest.setEmail("test@example.com");
        registerRequest.setPassword("ValidP@ss123");
        registerRequest.setFirstName("AB"); // 2 characters (minimum)
        registerRequest.setLastName("CD"); // 2 characters (minimum)
        registerRequest.setPhone("+1234567890");
        registerRequest.setRole("PASSENGER");

        // When
        Set<ConstraintViolation<RegisterRequest>> violations = validator.validate(registerRequest);

        // Then
        assertThat(violations).isEmpty();

        // Test maximum length
        registerRequest.setFirstName("A".repeat(50)); // 50 characters (maximum)
        registerRequest.setLastName("B".repeat(50)); // 50 characters (maximum)

        violations = validator.validate(registerRequest);
        assertThat(violations).isEmpty();
    }

    @Test
    @DisplayName("Should reject names that are too short or too long")
    void shouldRejectNamesOutOfRange() {
        // Given - too short
        registerRequest.setEmail("test@example.com");
        registerRequest.setPassword("ValidP@ss123");
        registerRequest.setFirstName("A"); // 1 character (too short)
        registerRequest.setLastName("ValidLast");
        registerRequest.setPhone("+1234567890");
        registerRequest.setRole("PASSENGER");

        // When
        Set<ConstraintViolation<RegisterRequest>> violations = validator.validate(registerRequest);

        // Then
        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getMessage())
                .isEqualTo("First name must be between 2 and 50 characters");

        // Test too long
        registerRequest.setFirstName("A".repeat(51)); // 51 characters (too long)
        violations = validator.validate(registerRequest);
        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getMessage())
                .isEqualTo("First name must be between 2 and 50 characters");
    }
}
