package com.airtravel.auth_service.mapper;

import com.airtravel.auth_service.dto.LoginResponse;
import com.airtravel.auth_service.dto.RegisterRequest;
import com.airtravel.auth_service.entity.User;
import com.airtravel.auth_service.mapper.UserMapper.UserProfileResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Comprehensive tests for UserMapper to achieve 100% coverage
 */
@DisplayName("UserMapper Tests")
class UserMapperTest {

    private UserMapper userMapper;

    @BeforeEach
    void setUp() {
        userMapper = new UserMapper();
    }

    @Nested
    @DisplayName("RegisterRequest to User Entity Mapping Tests")
    class RegisterRequestToUserEntityTests {

        @Test
        @DisplayName("Should map valid RegisterRequest to User entity")
        void shouldMapValidRegisterRequestToUserEntity() {
            // Given
            RegisterRequest request = new RegisterRequest(
                    "test@example.com",
                    "Password123!",
                    "John",
                    "Doe",
                    "+1234567890",
                    "PASSENGER"
            );

            // When
            User user = userMapper.toEntity(request);

            // Then
            assertThat(user).isNotNull();
            assertThat(user.getEmail()).isEqualTo("test@example.com");
            assertThat(user.getFirstName()).isEqualTo("John");
            assertThat(user.getLastName()).isEqualTo("Doe");
            assertThat(user.getPhone()).isEqualTo("+1234567890");
            assertThat(user.getRole()).isEqualTo(User.Role.PASSENGER);
            assertThat(user.getStatus()).isEqualTo(User.Status.ACTIVE);
            assertThat(user.getCreatedAt()).isNotNull();
            assertThat(user.getUpdatedAt()).isNotNull();
        }

        @Test
        @DisplayName("Should handle null RegisterRequest")
        void shouldHandleNullRegisterRequest() {
            // When
            User user = userMapper.toEntity(null);

            // Then
            assertThat(user).isNull();
        }

        @Test
        @DisplayName("Should trim whitespace from string fields")
        void shouldTrimWhitespaceFromStringFields() {
            // Given
            RegisterRequest request = new RegisterRequest(
                    "  test@example.com  ",
                    "Password123!",
                    "  John  ",
                    "  Doe  ",
                    "  +1234567890  ",
                    "  ADMIN  "
            );

            // When
            User user = userMapper.toEntity(request);

            // Then
            assertThat(user.getEmail()).isEqualTo("test@example.com");
            assertThat(user.getFirstName()).isEqualTo("John");
            assertThat(user.getLastName()).isEqualTo("Doe");
            assertThat(user.getPhone()).isEqualTo("+1234567890");
            assertThat(user.getRole()).isEqualTo(User.Role.ADMIN);
        }

        @Test
        @DisplayName("Should handle null string fields")
        void shouldHandleNullStringFields() {
            // Given
            RegisterRequest request = new RegisterRequest();
            request.setEmail(null);
            request.setFirstName(null);
            request.setLastName(null);
            request.setPhone(null);
            request.setRole(null);

            // When
            User user = userMapper.toEntity(request);

            // Then
            assertThat(user).isNotNull();
            assertThat(user.getEmail()).isNull();
            assertThat(user.getFirstName()).isNull();
            assertThat(user.getLastName()).isNull();
            assertThat(user.getPhone()).isNull();
            assertThat(user.getRole()).isNull();
            assertThat(user.getStatus()).isEqualTo(User.Status.ACTIVE);
        }

        @Test
        @DisplayName("Should handle case insensitive role conversion")
        void shouldHandleCaseInsensitiveRoleConversion() {
            // Given - lowercase role
            RegisterRequest request = new RegisterRequest(
                    "test@example.com",
                    "Password123!",
                    "John",
                    "Doe",
                    "+1234567890",
                    "passenger"
            );

            // When
            User user = userMapper.toEntity(request);

            // Then
            assertThat(user.getRole()).isEqualTo(User.Role.PASSENGER);

            // Test mixed case
            request.setRole("AdMiN");
            user = userMapper.toEntity(request);
            assertThat(user.getRole()).isEqualTo(User.Role.ADMIN);
        }

        @Test
        @DisplayName("Should set default timestamps")
        void shouldSetDefaultTimestamps() {
            // Given
            RegisterRequest request = new RegisterRequest(
                    "test@example.com",
                    "Password123!",
                    "John",
                    "Doe",
                    "+1234567890",
                    "PASSENGER"
            );

            LocalDateTime beforeMapping = LocalDateTime.now().minusSeconds(1);

            // When
            User user = userMapper.toEntity(request);

            LocalDateTime afterMapping = LocalDateTime.now().plusSeconds(1);

            // Then
            assertThat(user.getCreatedAt()).isAfter(beforeMapping);
            assertThat(user.getCreatedAt()).isBefore(afterMapping);
            assertThat(user.getUpdatedAt()).isAfter(beforeMapping);
            assertThat(user.getUpdatedAt()).isBefore(afterMapping);
        }
    }

    @Nested
    @DisplayName("User Entity to LoginResponse Mapping Tests")
    class UserEntityToLoginResponseTests {

        @Test
        @DisplayName("Should map User entity to LoginResponse")
        void shouldMapUserEntityToLoginResponse() {
            // Given
            User user = createTestUser();
            String token = "jwt.token.here";
            String refreshToken = "refresh.token.here";
            Long expiresIn = 3600L;
            List<String> permissions = Arrays.asList("FLIGHT_SEARCH", "BOOKING_MANAGE");

            // When
            LoginResponse response = userMapper.toLoginResponse(user, token, refreshToken, expiresIn, permissions);

            // Then
            assertThat(response).isNotNull();
            assertThat(response.getToken()).isEqualTo(token);
            assertThat(response.getRefreshToken()).isEqualTo(refreshToken);
            assertThat(response.getExpiresIn()).isEqualTo(expiresIn);
            assertThat(response.getUserId()).isEqualTo(user.getUserId());
            assertThat(response.getEmail()).isEqualTo(user.getEmail());
            assertThat(response.getRole()).isEqualTo(user.getRole().name());
            assertThat(response.getFirstName()).isEqualTo(user.getFirstName());
            assertThat(response.getLastName()).isEqualTo(user.getLastName());
            assertThat(response.getPermissions()).isEqualTo(permissions);
        }

        @Test
        @DisplayName("Should handle null User entity")
        void shouldHandleNullUserEntity() {
            // When
            LoginResponse response = userMapper.toLoginResponse(null, "token", "refresh", 3600L, Arrays.asList("PERM"));

            // Then
            assertThat(response).isNull();
        }

        @Test
        @DisplayName("Should handle null permissions list")
        void shouldHandleNullPermissionsList() {
            // Given
            User user = createTestUser();

            // When
            LoginResponse response = userMapper.toLoginResponse(user, "token", "refresh", 3600L, null);

            // Then
            assertThat(response).isNotNull();
            assertThat(response.getPermissions()).isNull();
        }

        @Test
        @DisplayName("Should handle empty permissions list")
        void shouldHandleEmptyPermissionsList() {
            // Given
            User user = createTestUser();

            // When
            LoginResponse response = userMapper.toLoginResponse(user, "token", "refresh", 3600L, Collections.emptyList());

            // Then
            assertThat(response).isNotNull();
            assertThat(response.getPermissions()).isEmpty();
        }
    }

    @Nested
    @DisplayName("User Entity to UserProfileResponse Mapping Tests")
    class UserEntityToUserProfileResponseTests {

        @Test
        @DisplayName("Should map User entity to UserProfileResponse")
        void shouldMapUserEntityToUserProfileResponse() {
            // Given
            User user = createTestUser();

            // When
            UserProfileResponse response = userMapper.toUserProfileResponse(user);

            // Then
            assertThat(response).isNotNull();
            assertThat(response.getUserId()).isEqualTo(user.getUserId());
            assertThat(response.getEmail()).isEqualTo(user.getEmail());
            assertThat(response.getFirstName()).isEqualTo(user.getFirstName());
            assertThat(response.getLastName()).isEqualTo(user.getLastName());
            assertThat(response.getPhone()).isEqualTo(user.getPhone());
            assertThat(response.getRole()).isEqualTo(user.getRole().name());
            assertThat(response.getStatus()).isEqualTo(user.getStatus().name());
            assertThat(response.getCreatedAt()).isEqualTo(user.getCreatedAt());
            assertThat(response.getUpdatedAt()).isEqualTo(user.getUpdatedAt());
        }

        @Test
        @DisplayName("Should handle null User entity for profile response")
        void shouldHandleNullUserEntityForProfileResponse() {
            // When
            UserProfileResponse response = userMapper.toUserProfileResponse(null);

            // Then
            assertThat(response).isNull();
        }

        @Test
        @DisplayName("Should convert enum roles to strings")
        void shouldConvertEnumRolesToStrings() {
            // Given
            User adminUser = createTestUser();
            adminUser.setRole(User.Role.ADMIN);

            User passengerUser = createTestUser();
            passengerUser.setRole(User.Role.PASSENGER);

            // When
            UserProfileResponse adminResponse = userMapper.toUserProfileResponse(adminUser);
            UserProfileResponse passengerResponse = userMapper.toUserProfileResponse(passengerUser);

            // Then
            assertThat(adminResponse.getRole()).isEqualTo("ADMIN");
            assertThat(passengerResponse.getRole()).isEqualTo("PASSENGER");
        }

        @Test
        @DisplayName("Should convert enum status to strings")
        void shouldConvertEnumStatusToStrings() {
            // Given
            User activeUser = createTestUser();
            activeUser.setStatus(User.Status.ACTIVE);

            User inactiveUser = createTestUser();
            inactiveUser.setStatus(User.Status.INACTIVE);

            // When
            UserProfileResponse activeResponse = userMapper.toUserProfileResponse(activeUser);
            UserProfileResponse inactiveResponse = userMapper.toUserProfileResponse(inactiveUser);

            // Then
            assertThat(activeResponse.getStatus()).isEqualTo("ACTIVE");
            assertThat(inactiveResponse.getStatus()).isEqualTo("INACTIVE");
        }
    }

    @Nested
    @DisplayName("Update Entity from Request Tests")
    class UpdateEntityFromRequestTests {

        @Test
        @DisplayName("Should update User entity from RegisterRequest")
        void shouldUpdateUserEntityFromRegisterRequest() {
            // Given
            User existingUser = createTestUser();
            RegisterRequest updateRequest = new RegisterRequest(
                    "updated@example.com",
                    "NewPassword123!",
                    "Jane",
                    "Smith",
                    "+9876543210",
                    "ADMIN"
            );

            LocalDateTime originalCreatedAt = existingUser.getCreatedAt();
            LocalDateTime beforeUpdate = LocalDateTime.now().minusSeconds(1);

            // When
            userMapper.updateEntityFromRequest(existingUser, updateRequest);

            LocalDateTime afterUpdate = LocalDateTime.now().plusSeconds(1);

            // Then
            assertThat(existingUser.getEmail()).isEqualTo("updated@example.com");
            assertThat(existingUser.getFirstName()).isEqualTo("Jane");
            assertThat(existingUser.getLastName()).isEqualTo("Smith");
            assertThat(existingUser.getPhone()).isEqualTo("+9876543210");
            assertThat(existingUser.getRole()).isEqualTo(User.Role.ADMIN);
            assertThat(existingUser.getCreatedAt()).isEqualTo(originalCreatedAt); // Should not change
            assertThat(existingUser.getUpdatedAt()).isAfter(beforeUpdate);
            assertThat(existingUser.getUpdatedAt()).isBefore(afterUpdate);
        }

        @Test
        @DisplayName("Should handle null User entity in update")
        void shouldHandleNullUserEntityInUpdate() {
            // Given
            RegisterRequest request = new RegisterRequest();

            // When & Then - should not throw exception
            assertThatNoException().isThrownBy(() ->
                userMapper.updateEntityFromRequest(null, request)
            );
        }

        @Test
        @DisplayName("Should handle null RegisterRequest in update")
        void shouldHandleNullRegisterRequestInUpdate() {
            // Given
            User user = createTestUser();
            String originalEmail = user.getEmail();

            // When
            userMapper.updateEntityFromRequest(user, null);

            // Then - user should remain unchanged
            assertThat(user.getEmail()).isEqualTo(originalEmail);
        }

        @Test
        @DisplayName("Should handle null fields in update request")
        void shouldHandleNullFieldsInUpdateRequest() {
            // Given
            User existingUser = createTestUser();
            String originalEmail = existingUser.getEmail();
            String originalFirstName = existingUser.getFirstName();

            RegisterRequest partialRequest = new RegisterRequest();
            partialRequest.setEmail(null);
            partialRequest.setFirstName("UpdatedFirst");
            partialRequest.setLastName(null);
            partialRequest.setPhone(null);
            partialRequest.setRole(null);

            // When
            userMapper.updateEntityFromRequest(existingUser, partialRequest);

            // Then - only non-null fields should be updated
            assertThat(existingUser.getEmail()).isEqualTo(originalEmail); // unchanged
            assertThat(existingUser.getFirstName()).isEqualTo("UpdatedFirst"); // changed
        }

        @Test
        @DisplayName("Should trim whitespace in update request")
        void shouldTrimWhitespaceInUpdateRequest() {
            // Given
            User existingUser = createTestUser();
            RegisterRequest request = new RegisterRequest();
            request.setEmail("  updated@test.com  ");
            request.setFirstName("  UpdatedFirst  ");
            request.setLastName("  UpdatedLast  ");
            request.setPhone("  +1111111111  ");
            request.setRole("  ADMIN  ");

            // When
            userMapper.updateEntityFromRequest(existingUser, request);

            // Then
            assertThat(existingUser.getEmail()).isEqualTo("updated@test.com");
            assertThat(existingUser.getFirstName()).isEqualTo("UpdatedFirst");
            assertThat(existingUser.getLastName()).isEqualTo("UpdatedLast");
            assertThat(existingUser.getPhone()).isEqualTo("+1111111111");
            assertThat(existingUser.getRole()).isEqualTo(User.Role.ADMIN);
        }
    }

    @Nested
    @DisplayName("UserProfileResponse Inner Class Tests")
    class UserProfileResponseInnerClassTests {

        @Test
        @DisplayName("Should create UserProfileResponse with default constructor")
        void shouldCreateUserProfileResponseWithDefaultConstructor() {
            // When
            UserProfileResponse response = new UserProfileResponse();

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
        @DisplayName("Should set and get all UserProfileResponse fields")
        void shouldSetAndGetAllUserProfileResponseFields() {
            // Given
            UserProfileResponse response = new UserProfileResponse();
            Long userId = 123L;
            String email = "test@example.com";
            String firstName = "John";
            String lastName = "Doe";
            String phone = "+1234567890";
            String role = "ADMIN";
            String status = "ACTIVE";
            LocalDateTime createdAt = LocalDateTime.of(2023, 1, 1, 10, 0, 0);
            LocalDateTime updatedAt = LocalDateTime.of(2023, 6, 1, 15, 30, 0);

            // When
            response.setUserId(userId);
            response.setEmail(email);
            response.setFirstName(firstName);
            response.setLastName(lastName);
            response.setPhone(phone);
            response.setRole(role);
            response.setStatus(status);
            response.setCreatedAt(createdAt);
            response.setUpdatedAt(updatedAt);

            // Then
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
        @DisplayName("Should handle null values in UserProfileResponse")
        void shouldHandleNullValuesInUserProfileResponse() {
            // Given
            UserProfileResponse response = new UserProfileResponse();

            // When
            response.setUserId(null);
            response.setEmail(null);
            response.setFirstName(null);
            response.setLastName(null);
            response.setPhone(null);
            response.setRole(null);
            response.setStatus(null);
            response.setCreatedAt(null);
            response.setUpdatedAt(null);

            // Then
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
    }

    // Helper method
    private User createTestUser() {
        User user = new User();
        user.setUserId(1L);
        user.setEmail("test@example.com");
        user.setFirstName("John");
        user.setLastName("Doe");
        user.setPhone("+1234567890");
        user.setRole(User.Role.PASSENGER);
        user.setStatus(User.Status.ACTIVE);
        user.setCreatedAt(LocalDateTime.of(2023, 1, 1, 10, 0, 0));
        user.setUpdatedAt(LocalDateTime.of(2023, 6, 1, 15, 30, 0));
        return user;
    }
}
