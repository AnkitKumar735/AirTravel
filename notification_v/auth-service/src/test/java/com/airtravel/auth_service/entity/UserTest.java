package com.airtravel.auth_service.entity;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for User Entity
 * Tests constructors, getters, setters, validation, equals, hashCode, toString
 */
@DisplayName("User Entity Tests")
class UserTest {

    private Validator validator;

    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    @DisplayName("Should create User with default constructor")
    void shouldCreateUserWithDefaultConstructor() {
        // When
        User user = new User();

        // Then
        assertThat(user).isNotNull();
        assertThat(user.getUserId()).isNull();
        assertThat(user.getEmail()).isNull();
        assertThat(user.getPassword()).isNull();
        assertThat(user.getRole()).isNull();
        assertThat(user.getFirstName()).isNull();
        assertThat(user.getLastName()).isNull();
        assertThat(user.getPhone()).isNull();
        assertThat(user.getStatus()).isEqualTo(User.Status.ACTIVE); // Default value
        assertThat(user.getCreatedAt()).isNotNull(); // Set in constructor
    }

    @Test
    @DisplayName("Should test all getters and setters")
    void shouldTestAllGettersAndSetters() {
        // Given
        User user = new User();
        Long userId = 1L;
        String email = "test@example.com";
        String password = "hashedPassword";
        User.Role role = User.Role.PASSENGER;
        String firstName = "John";
        String lastName = "Doe";
        String phone = "+1234567890";
        User.Status status = User.Status.INACTIVE;
        LocalDateTime createdAt = LocalDateTime.now();
        LocalDateTime updatedAt = LocalDateTime.now();

        // When & Then
        user.setUserId(userId);
        assertThat(user.getUserId()).isEqualTo(userId);

        user.setEmail(email);
        assertThat(user.getEmail()).isEqualTo(email);

        user.setPassword(password);
        assertThat(user.getPassword()).isEqualTo(password);

        user.setRole(role);
        assertThat(user.getRole()).isEqualTo(role);

        user.setFirstName(firstName);
        assertThat(user.getFirstName()).isEqualTo(firstName);

        user.setLastName(lastName);
        assertThat(user.getLastName()).isEqualTo(lastName);

        user.setPhone(phone);
        assertThat(user.getPhone()).isEqualTo(phone);

        user.setStatus(status);
        assertThat(user.getStatus()).isEqualTo(status);

        user.setCreatedAt(createdAt);
        assertThat(user.getCreatedAt()).isEqualTo(createdAt);

        user.setUpdatedAt(updatedAt);
        assertThat(user.getUpdatedAt()).isEqualTo(updatedAt);
    }

    @Test
    @DisplayName("Should validate valid User entity")
    void shouldValidateValidUser() {
        // Given
        User user = createValidUser();

        // When
        Set<ConstraintViolation<User>> violations = validator.validate(user);

        // Then
        assertThat(violations).isEmpty();
    }

    @Test
    @DisplayName("Should fail validation when email is invalid")
    void shouldFailValidationWhenEmailIsInvalid() {
        // Given
        User user = createValidUser();
        user.setEmail("invalid-email");

        // When
        Set<ConstraintViolation<User>> violations = validator.validate(user);

        // Then
        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getMessage()).isEqualTo("Invalid email format");
    }

    @Test
    @DisplayName("Should fail validation when required fields are missing")
    void shouldFailValidationWhenRequiredFieldsMissing() {
        // Given
        User user = new User();
        // Leave all required fields null

        // When
        Set<ConstraintViolation<User>> violations = validator.validate(user);

        // Then
        assertThat(violations).isNotEmpty();
        // Should have violations for email, password, firstName, lastName
    }

    @Test
    @DisplayName("Should test Role enum values")
    void shouldTestRoleEnumValues() {
        // When & Then
        assertThat(User.Role.ADMIN).isNotNull();
        assertThat(User.Role.PASSENGER).isNotNull();
        assertThat(User.Role.values()).hasSize(2);
        assertThat(User.Role.valueOf("ADMIN")).isEqualTo(User.Role.ADMIN);
        assertThat(User.Role.valueOf("PASSENGER")).isEqualTo(User.Role.PASSENGER);
    }

    @Test
    @DisplayName("Should test Status enum values")
    void shouldTestStatusEnumValues() {
        // When & Then
        assertThat(User.Status.ACTIVE).isNotNull();
        assertThat(User.Status.INACTIVE).isNotNull();
        assertThat(User.Status.values()).hasSize(2);
        assertThat(User.Status.valueOf("ACTIVE")).isEqualTo(User.Status.ACTIVE);
        assertThat(User.Status.valueOf("INACTIVE")).isEqualTo(User.Status.INACTIVE);
    }

    @Test
    @DisplayName("Should test equals and hashCode")
    void shouldTestEqualsAndHashCode() {
        // Given
        User user1 = createValidUser();
        user1.setUserId(1L);
        
        User user2 = createValidUser();
        user2.setUserId(1L);
        
        User user3 = createValidUser();
        user3.setUserId(2L);

        // When & Then
        assertThat(user1).isEqualTo(user2);
        assertThat(user1.hashCode()).isEqualTo(user2.hashCode());
        assertThat(user1).isNotEqualTo(user3);
        assertThat(user1).isNotEqualTo(null);
        assertThat(user1).isNotEqualTo("string");
    }

    @Test
    @DisplayName("Should test toString method")
    void shouldTestToString() {
        // Given
        User user = createValidUser();
        user.setUserId(1L);

        // When
        String toString = user.toString();

        // Then
        assertThat(toString).contains("User");
        assertThat(toString).contains("userId=1");
        assertThat(toString).contains("email=test@example.com");
    }

    @Test
    @DisplayName("Should set default values correctly")
    void shouldSetDefaultValuesCorrectly() {
        // When
        User user = new User();

        // Then
        assertThat(user.getStatus()).isEqualTo(User.Status.ACTIVE);
        assertThat(user.getCreatedAt()).isNotNull();
        assertThat(user.getCreatedAt()).isBeforeOrEqualTo(LocalDateTime.now());
    }

    @Test
    @DisplayName("Should handle phone number validation")
    void shouldHandlePhoneNumberValidation() {
        // Given
        User user = createValidUser();

        // Test valid phone numbers
        user.setPhone("+1234567890");
        Set<ConstraintViolation<User>> violations1 = validator.validate(user);
        assertThat(violations1).isEmpty();

        user.setPhone("+919876543210");
        Set<ConstraintViolation<User>> violations2 = validator.validate(user);
        assertThat(violations2).isEmpty();

        // Test invalid phone number
        user.setPhone("invalid-phone");
        Set<ConstraintViolation<User>> violations3 = validator.validate(user);
        assertThat(violations3).hasSize(1);
        assertThat(violations3.iterator().next().getMessage()).isEqualTo("Invalid phone number");
    }

    // Helper method
    private User createValidUser() {
        User user = new User();
        user.setEmail("test@example.com");
        user.setPassword("hashedPassword");
        user.setRole(User.Role.PASSENGER);
        user.setFirstName("John");
        user.setLastName("Doe");
        user.setPhone("+1234567890");
        user.setStatus(User.Status.ACTIVE);
        return user;
    }
}
