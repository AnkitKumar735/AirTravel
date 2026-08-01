package com.airtravel.auth_service.dto;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

/**
 * Comprehensive tests for UsersListResponse DTO to achieve 100% coverage
 */
@DisplayName("UsersListResponse Tests")
class UsersListResponseTest {

    private UsersListResponse usersListResponse;

    @BeforeEach
    void setUp() {
        usersListResponse = new UsersListResponse();
    }

    @Test
    @DisplayName("Should create UsersListResponse with default constructor")
    void shouldCreateUsersListResponseWithDefaultConstructor() {
        // When
        UsersListResponse response = new UsersListResponse();

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getRole()).isNull();
        assertThat(response.getCount()).isEqualTo(0);
        assertThat(response.getUsers()).isNull();
    }

    @Test
    @DisplayName("Should create UsersListResponse with parameterized constructor")
    void shouldCreateUsersListResponseWithParameterizedConstructor() {
        // Given
        String role = "PASSENGER";
        int count = 2;
        List<UserResponse> users = createSampleUsers();

        // When
        UsersListResponse response = new UsersListResponse(role, count, users);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getRole()).isEqualTo(role);
        assertThat(response.getCount()).isEqualTo(count);
        assertThat(response.getUsers()).isEqualTo(users);
        assertThat(response.getUsers()).hasSize(2);
    }

    @Test
    @DisplayName("Should set and get role correctly")
    void shouldSetAndGetRoleCorrectly() {
        // Given
        String role = "ADMIN";

        // When
        usersListResponse.setRole(role);

        // Then
        assertThat(usersListResponse.getRole()).isEqualTo(role);
    }

    @Test
    @DisplayName("Should set and get count correctly")
    void shouldSetAndGetCountCorrectly() {
        // Given
        int count = 5;

        // When
        usersListResponse.setCount(count);

        // Then
        assertThat(usersListResponse.getCount()).isEqualTo(count);
    }

    @Test
    @DisplayName("Should set and get users list correctly")
    void shouldSetAndGetUsersListCorrectly() {
        // Given
        List<UserResponse> users = createSampleUsers();

        // When
        usersListResponse.setUsers(users);

        // Then
        assertThat(usersListResponse.getUsers()).isEqualTo(users);
        assertThat(usersListResponse.getUsers()).hasSize(2);
    }

    @Test
    @DisplayName("Should handle null role")
    void shouldHandleNullRole() {
        // When
        usersListResponse.setRole(null);

        // Then
        assertThat(usersListResponse.getRole()).isNull();
    }

    @Test
    @DisplayName("Should handle empty role")
    void shouldHandleEmptyRole() {
        // When
        usersListResponse.setRole("");

        // Then
        assertThat(usersListResponse.getRole()).isEmpty();
    }

    @Test
    @DisplayName("Should handle zero count")
    void shouldHandleZeroCount() {
        // When
        usersListResponse.setCount(0);

        // Then
        assertThat(usersListResponse.getCount()).isEqualTo(0);
    }

    @Test
    @DisplayName("Should handle negative count")
    void shouldHandleNegativeCount() {
        // When
        usersListResponse.setCount(-1);

        // Then
        assertThat(usersListResponse.getCount()).isEqualTo(-1);
    }

    @Test
    @DisplayName("Should handle large count")
    void shouldHandleLargeCount() {
        // Given
        int largeCount = Integer.MAX_VALUE;

        // When
        usersListResponse.setCount(largeCount);

        // Then
        assertThat(usersListResponse.getCount()).isEqualTo(largeCount);
    }

    @Test
    @DisplayName("Should handle null users list")
    void shouldHandleNullUsersList() {
        // When
        usersListResponse.setUsers(null);

        // Then
        assertThat(usersListResponse.getUsers()).isNull();
    }

    @Test
    @DisplayName("Should handle empty users list")
    void shouldHandleEmptyUsersList() {
        // Given
        List<UserResponse> emptyUsers = Collections.emptyList();

        // When
        usersListResponse.setUsers(emptyUsers);

        // Then
        assertThat(usersListResponse.getUsers()).isEmpty();
        assertThat(usersListResponse.getUsers()).hasSize(0);
    }

    @Test
    @DisplayName("Should handle single user in list")
    void shouldHandleSingleUserInList() {
        // Given
        List<UserResponse> singleUser = Arrays.asList(createUserResponse(1L, "single@test.com"));

        // When
        usersListResponse.setUsers(singleUser);

        // Then
        assertThat(usersListResponse.getUsers()).hasSize(1);
        assertThat(usersListResponse.getUsers().get(0).getEmail()).isEqualTo("single@test.com");
    }

    @Test
    @DisplayName("Should handle large users list")
    void shouldHandleLargeUsersList() {
        // Given
        List<UserResponse> largeUsersList = new ArrayList<>();
        for (int i = 0; i < 1000; i++) {
            largeUsersList.add(createUserResponse((long) i, "user" + i + "@test.com"));
        }

        // When
        usersListResponse.setUsers(largeUsersList);

        // Then
        assertThat(usersListResponse.getUsers()).hasSize(1000);
        assertThat(usersListResponse.getUsers().get(0).getEmail()).isEqualTo("user0@test.com");
        assertThat(usersListResponse.getUsers().get(999).getEmail()).isEqualTo("user999@test.com");
    }

    @Test
    @DisplayName("Should handle all role types")
    void shouldHandleAllRoleTypes() {
        // Test ADMIN role
        usersListResponse.setRole("ADMIN");
        assertThat(usersListResponse.getRole()).isEqualTo("ADMIN");

        // Test PASSENGER role
        usersListResponse.setRole("PASSENGER");
        assertThat(usersListResponse.getRole()).isEqualTo("PASSENGER");

        // Test custom role
        usersListResponse.setRole("CUSTOM_ROLE");
        assertThat(usersListResponse.getRole()).isEqualTo("CUSTOM_ROLE");
    }

    @Test
    @DisplayName("Should handle role with special characters")
    void shouldHandleRoleWithSpecialCharacters() {
        // Given
        String specialRole = "SUPER-ADMIN_LEVEL_1";

        // When
        usersListResponse.setRole(specialRole);

        // Then
        assertThat(usersListResponse.getRole()).isEqualTo(specialRole);
    }

    @Test
    @DisplayName("Should maintain count and users list consistency")
    void shouldMaintainCountAndUsersListConsistency() {
        // Given
        List<UserResponse> users = createSampleUsers();
        int actualCount = users.size();

        // When
        usersListResponse.setCount(actualCount);
        usersListResponse.setUsers(users);

        // Then
        assertThat(usersListResponse.getCount()).isEqualTo(actualCount);
        assertThat(usersListResponse.getUsers()).hasSize(actualCount);
    }

    @Test
    @DisplayName("Should handle mismatched count and users list size")
    void shouldHandleMismatchedCountAndUsersListSize() {
        // Given
        List<UserResponse> users = createSampleUsers(); // size = 2
        int differentCount = 5;

        // When
        usersListResponse.setCount(differentCount);
        usersListResponse.setUsers(users);

        // Then
        assertThat(usersListResponse.getCount()).isEqualTo(differentCount);
        assertThat(usersListResponse.getUsers()).hasSize(2); // actual size different from count
    }

    @Test
    @DisplayName("Should handle users with different roles")
    void shouldHandleUsersWithDifferentRoles() {
        // Given
        List<UserResponse> mixedUsers = Arrays.asList(
                createUserResponseWithRole(1L, "admin@test.com", "ADMIN"),
                createUserResponseWithRole(2L, "passenger@test.com", "PASSENGER")
        );

        // When
        usersListResponse.setRole("ALL");
        usersListResponse.setCount(2);
        usersListResponse.setUsers(mixedUsers);

        // Then
        assertThat(usersListResponse.getUsers()).hasSize(2);
        assertThat(usersListResponse.getUsers().get(0).getRole()).isEqualTo("ADMIN");
        assertThat(usersListResponse.getUsers().get(1).getRole()).isEqualTo("PASSENGER");
    }

    @Test
    @DisplayName("Should handle users with null properties")
    void shouldHandleUsersWithNullProperties() {
        // Given
        UserResponse userWithNulls = new UserResponse();
        userWithNulls.setUserId(1L);
        // Other properties remain null

        List<UserResponse> usersWithNulls = Arrays.asList(userWithNulls);

        // When
        usersListResponse.setUsers(usersWithNulls);

        // Then
        assertThat(usersListResponse.getUsers()).hasSize(1);
        assertThat(usersListResponse.getUsers().get(0).getUserId()).isEqualTo(1L);
        assertThat(usersListResponse.getUsers().get(0).getEmail()).isNull();
    }

    @Test
    @DisplayName("Should handle complete scenario with all fields set")
    void shouldHandleCompleteScenarioWithAllFieldsSet() {
        // Given
        String role = "PASSENGER";
        List<UserResponse> users = createSampleUsers();
        int count = users.size();

        // When
        UsersListResponse completeResponse = new UsersListResponse(role, count, users);

        // Then
        assertThat(completeResponse.getRole()).isEqualTo(role);
        assertThat(completeResponse.getCount()).isEqualTo(count);
        assertThat(completeResponse.getUsers()).isEqualTo(users);
        assertThat(completeResponse.getUsers()).allSatisfy(user -> {
            assertThat(user.getUserId()).isNotNull();
            assertThat(user.getEmail()).isNotNull();
        });
    }

    // Helper methods
    private List<UserResponse> createSampleUsers() {
        return Arrays.asList(
                createUserResponse(1L, "user1@test.com"),
                createUserResponse(2L, "user2@test.com")
        );
    }

    private UserResponse createUserResponse(Long userId, String email) {
        UserResponse user = new UserResponse();
        user.setUserId(userId);
        user.setEmail(email);
        user.setFirstName("First" + userId);
        user.setLastName("Last" + userId);
        user.setPhone("+123456789" + userId);
        user.setRole("PASSENGER");
        user.setStatus("ACTIVE");
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        return user;
    }

    private UserResponse createUserResponseWithRole(Long userId, String email, String role) {
        UserResponse user = createUserResponse(userId, email);
        user.setRole(role);
        return user;
    }
}
