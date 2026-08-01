package com.airtravel.auth_service.controller;

import com.airtravel.auth_service.dto.LoginRequest;
import com.airtravel.auth_service.dto.LoginResponse;
import com.airtravel.auth_service.dto.ProfileUpdateRequest;
import com.airtravel.auth_service.dto.RegisterRequest;
import com.airtravel.auth_service.entity.User;
import com.airtravel.auth_service.mapper.UserMapper;
import com.airtravel.auth_service.repository.UserRepository;
import com.airtravel.auth_service.service.AuthService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Unit tests for AuthController
 * Tests individual methods with mocked dependencies
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("AuthController Unit Tests")
class AuthControllerTest {

    @Mock
    private AuthService authService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private AuthController authController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(authController).build();
        objectMapper = new ObjectMapper();
    }

    @Nested
    @DisplayName("User Registration Tests")
    class UserRegistrationTests {

        @Test
        @DisplayName("Should register user successfully")
        void shouldRegisterUserSuccessfully() throws Exception {
            // Given
            RegisterRequest registerRequest = new RegisterRequest(
                    "test@example.com",
                    "Test@123456",
                    "John",
                    "Doe",
                    "+1234567890",
                    "PASSENGER"
            );

            doNothing().when(authService).registerUser(any(RegisterRequest.class));

            // When & Then
            mockMvc.perform(post("/api/auth/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(registerRequest)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.message").value("User registered successfully"))
                    .andExpect(jsonPath("$.email").value("test@example.com"))
                    .andExpect(jsonPath("$.role").value("PASSENGER"));

            verify(authService).registerUser(any(RegisterRequest.class));
        }

        @Test
        @DisplayName("Should handle registration failure")
        void shouldHandleRegistrationFailure() throws Exception {
            // Given
            RegisterRequest registerRequest = new RegisterRequest(
                    "existing@example.com",
                    "Test@123456",
                    "John",
                    "Doe",
                    "+1234567890",
                    "PASSENGER"
            );

            doThrow(new IllegalArgumentException("Email already exists"))
                    .when(authService).registerUser(any(RegisterRequest.class));

            // When & Then
            mockMvc.perform(post("/api/auth/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(registerRequest)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.message").value("Email already exists"));
        }
    }

    @Nested
    @DisplayName("User Authentication Tests")
    class UserAuthenticationTests {

        @Test
        @DisplayName("Should authenticate user successfully")
        void shouldAuthenticateUserSuccessfully() throws Exception {
            // Given
            LoginRequest loginRequest = new LoginRequest("test@example.com", "Test@123456");
            LoginResponse loginResponse = new LoginResponse(
                    "jwt-token",
                    "refresh-token",
                    3600L,
                    1L,
                    "test@example.com",
                    "PASSENGER",
                    "John",
                    "Doe",
                    Arrays.asList("READ_PROFILE", "UPDATE_PROFILE")
            );

            when(authService.authenticateUser(any(LoginRequest.class)))
                    .thenReturn(loginResponse);

            // When & Then
            mockMvc.perform(post("/api/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(loginRequest)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.token").value("jwt-token"))
                    .andExpect(jsonPath("$.refreshToken").value("refresh-token"))
                    .andExpect(jsonPath("$.userId").value(1))
                    .andExpect(jsonPath("$.email").value("test@example.com"));

            verify(authService).authenticateUser(any(LoginRequest.class));
        }

        @Test
        @DisplayName("Should handle authentication failure")
        void shouldHandleAuthenticationFailure() throws Exception {
            // Given
            LoginRequest loginRequest = new LoginRequest("test@example.com", "wrongpassword");

            when(authService.authenticateUser(any(LoginRequest.class)))
                    .thenThrow(new RuntimeException("Invalid credentials"));

            // When & Then
            mockMvc.perform(post("/api/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(loginRequest)))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.message").value("Invalid credentials"));
        }
    }

    @Nested
    @DisplayName("Token Refresh Tests")
    class TokenRefreshTests {

        @Test
        @DisplayName("Should refresh token successfully")
        void shouldRefreshTokenSuccessfully() throws Exception {
            // Given
            Map<String, String> request = Map.of("refreshToken", "valid-refresh-token");
            LoginResponse refreshResponse = new LoginResponse(
                    "new-jwt-token",
                    "new-refresh-token",
                    3600L,
                    1L,
                    "test@example.com",
                    "PASSENGER",
                    "John",
                    "Doe",
                    Arrays.asList("READ_PROFILE", "UPDATE_PROFILE")
            );

            when(authService.refreshToken("valid-refresh-token"))
                    .thenReturn(refreshResponse);

            // When & Then
            mockMvc.perform(post("/api/auth/refresh-token")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.token").value("new-jwt-token"));

            verify(authService).refreshToken("valid-refresh-token");
        }

        @Test
        @DisplayName("Should handle invalid refresh token")
        void shouldHandleInvalidRefreshToken() throws Exception {
            // Given
            Map<String, String> request = Map.of("refreshToken", "invalid-refresh-token");

            when(authService.refreshToken("invalid-refresh-token"))
                    .thenThrow(new RuntimeException("Invalid refresh token"));

            // When & Then
            mockMvc.perform(post("/api/auth/refresh-token")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.message").value("Invalid refresh token"));
        }
    }

    @Nested
    @DisplayName("User Profile Tests")
    class UserProfileTests {

        @Test
        @DisplayName("Should get user profile successfully")
        @WithMockUser(username = "test@example.com", roles = {"PASSENGER"})
        void shouldGetUserProfileSuccessfully() throws Exception {
            // Given
            UserMapper.UserProfileResponse profileResponse = createTestUserProfileResponse();
            when(authentication.getName()).thenReturn("test@example.com");
            when(authService.getUserProfile("test@example.com")).thenReturn(profileResponse);

            // When & Then
            mockMvc.perform(get("/api/auth/profile"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.userId").value(1))
                    .andExpect(jsonPath("$.email").value("test@example.com"))
                    .andExpect(jsonPath("$.firstName").value("John"))
                    .andExpect(jsonPath("$.lastName").value("Doe"));
        }

        @Test
        @DisplayName("Should update user profile successfully")
        @WithMockUser(username = "test@example.com", roles = {"PASSENGER"})
        void shouldUpdateUserProfileSuccessfully() throws Exception {
            // Given
            ProfileUpdateRequest updateRequest = new ProfileUpdateRequest(
                    "Jane", "Smith", "+9876543210"
            );
            UserMapper.UserProfileResponse updatedProfileResponse = createTestUserProfileResponse();
            updatedProfileResponse.setFirstName("Jane");
            updatedProfileResponse.setLastName("Smith");
            updatedProfileResponse.setPhone("+9876543210");

            when(authentication.getName()).thenReturn("test@example.com");
            when(authService.updateUserProfile("test@example.com", updateRequest)).thenReturn(updatedProfileResponse);

            // When & Then
            mockMvc.perform(put("/api/auth/profile")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(updateRequest)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.message").value("Profile updated successfully"));
        }
    }

    @Nested
    @DisplayName("Admin Operations Tests")
    class AdminOperationsTests {

        @Test
        @DisplayName("Should get all users for admin")
        @WithMockUser(username = "admin@example.com", roles = {"ADMIN"})
        void shouldGetAllUsersForAdmin() throws Exception {
            // Given
            List<UserMapper.UserProfileResponse> users = Arrays.asList(
                createTestUserProfileResponse(),
                createTestAdminProfileResponse()
            );
            when(authService.getAllUsers()).thenReturn(users);

            // When & Then
            mockMvc.perform(get("/api/auth/users"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isArray())
                    .andExpect(jsonPath("$.length()").value(2));

            verify(authService).getAllUsers();
        }

        @Test
        @DisplayName("Should get users by role")
        @WithMockUser(username = "admin@example.com", roles = {"ADMIN"})
        void shouldGetUsersByRole() throws Exception {
            // Given
            List<UserMapper.UserProfileResponse> passengers = Arrays.asList(createTestUserProfileResponse());
            when(authService.getUsersByRole(User.Role.PASSENGER)).thenReturn(passengers);

            // When & Then
            mockMvc.perform(get("/api/auth/users/role/passenger"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.role").value("PASSENGER"))
                    .andExpect(jsonPath("$.count").value(1))
                    .andExpect(jsonPath("$.users").isArray());
        }

        @Test
        @DisplayName("Should update user status")
        @WithMockUser(username = "admin@example.com", roles = {"ADMIN"})
        void shouldUpdateUserStatus() throws Exception {
            // Given
            UserMapper.UserProfileResponse updatedUser = createTestUserProfileResponse();
            updatedUser.setStatus("INACTIVE"); // Convert enum to string
            Map<String, String> request = Map.of("status", "INACTIVE");

            when(authService.updateUserStatus(1L, User.Status.INACTIVE)).thenReturn(updatedUser);

            // When & Then
            mockMvc.perform(put("/api/auth/users/1/status")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.message").value("User status updated successfully"));
        }
    }

    @Nested
    @DisplayName("Health Check Tests")
    class HealthCheckTests {

        @Test
        @DisplayName("Should return health status")
        void shouldReturnHealthStatus() throws Exception {
            mockMvc.perform(get("/api/auth/health"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("UP"))
                    .andExpect(jsonPath("$.service").value("Authentication Service"));
        }
    }

    // Helper methods
    private User createTestUser() {
        User user = new User();
        user.setUserId(1L);
        user.setEmail("test@example.com");
        user.setFirstName("John");
        user.setLastName("Doe");
        user.setPhone("+1234567890");
        user.setRole(User.Role.PASSENGER);
        user.setStatus(User.Status.ACTIVE);
        user.setCreatedAt(LocalDateTime.now());
        return user;
    }

    private User createTestAdminUser() {
        User admin = new User();
        admin.setUserId(2L);
        admin.setEmail("admin@example.com");
        admin.setFirstName("Admin");
        admin.setLastName("User");
        admin.setPhone("+1234567891");
        admin.setRole(User.Role.ADMIN);
        admin.setStatus(User.Status.ACTIVE);
        admin.setCreatedAt(LocalDateTime.now());
        return admin;
    }

    private UserMapper.UserProfileResponse createTestUserProfileResponse() {
        UserMapper.UserProfileResponse profileResponse = new UserMapper.UserProfileResponse();
        profileResponse.setUserId(1L);
        profileResponse.setEmail("test@example.com");
        profileResponse.setFirstName("John");
        profileResponse.setLastName("Doe");
        profileResponse.setPhone("+1234567890");
        profileResponse.setRole("PASSENGER"); // Convert enum to string
        profileResponse.setStatus("ACTIVE"); // Convert enum to string
        return profileResponse;
    }

    private UserMapper.UserProfileResponse createTestAdminProfileResponse() {
        UserMapper.UserProfileResponse profileResponse = new UserMapper.UserProfileResponse();
        profileResponse.setUserId(2L);
        profileResponse.setEmail("admin@example.com");
        profileResponse.setFirstName("Admin");
        profileResponse.setLastName("User");
        profileResponse.setPhone("+1234567891");
        profileResponse.setRole("ADMIN"); // Convert enum to string
        profileResponse.setStatus("ACTIVE"); // Convert enum to string
        return profileResponse;
    }
}
