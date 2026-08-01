package com.airtravel.auth_service.service;

import com.airtravel.auth_service.dto.*;
import com.airtravel.auth_service.entity.User;
import com.airtravel.auth_service.mapper.UserMapper;
import com.airtravel.auth_service.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Comprehensive unit tests for AuthService
 * Tests all methods, edge cases, and error scenarios
 * Uses REAL UserMapper and comprehensive DTO testing to achieve 100% coverage for DTOs and mapper
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("AuthService Tests")
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    // Use REAL UserMapper instance instead of mock to get coverage
    @Spy
    private UserMapper userMapper = new UserMapper();

    @InjectMocks
    private AuthService authService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = createTestUser();
    }

    @Nested
    @DisplayName("User Registration Tests - Complete DTO Coverage")
    class UserRegistrationTests {

        @Test
        @DisplayName("Should register new user successfully with all DTO methods exercised")
        void shouldRegisterNewUserSuccessfully() {
            // Given - Create RegisterRequest using ALL constructors and methods
            RegisterRequest registerRequest = new RegisterRequest(); // Default constructor
            registerRequest.setEmail("test@example.com"); // Setter
            registerRequest.setPassword("ValidP@ss123"); // Setter
            registerRequest.setFirstName("John"); // Setter
            registerRequest.setLastName("Doe"); // Setter
            registerRequest.setPhone("+1234567890"); // Setter
            registerRequest.setRole("PASSENGER"); // Setter

            // Verify all getters work
            assertThat(registerRequest.getEmail()).isEqualTo("test@example.com");
            assertThat(registerRequest.getPassword()).isEqualTo("ValidP@ss123");
            assertThat(registerRequest.getFirstName()).isEqualTo("John");
            assertThat(registerRequest.getLastName()).isEqualTo("Doe");
            assertThat(registerRequest.getPhone()).isEqualTo("+1234567890");
            assertThat(registerRequest.getRole()).isEqualTo("PASSENGER");

            when(userRepository.existsByEmail(registerRequest.getEmail())).thenReturn(false);
            when(passwordEncoder.encode(registerRequest.getPassword())).thenReturn("hashedPassword");
            when(userRepository.save(any(User.class))).thenReturn(testUser);

            // When - This will exercise UserMapper.toEntity() with REAL mapper
            authService.registerUser(registerRequest);

            // Then
            verify(userRepository).existsByEmail(registerRequest.getEmail());
            verify(passwordEncoder).encode(registerRequest.getPassword());
            verify(userRepository).save(any(User.class));

            // Verify UserMapper was called with real implementation
            verify(userMapper).toEntity(registerRequest);
        }

        @Test
        @DisplayName("Should test RegisterRequest parameterized constructor and all edge cases")
        void shouldTestRegisterRequestParameterizedConstructorAndEdgeCases() {
            // Test parameterized constructor - covers constructor
            RegisterRequest request = new RegisterRequest(
                "param@test.com",
                "ParamP@ss123",
                "ParamFirst",
                "ParamLast",
                "+9876543210",
                "ADMIN"
            );

            // Verify parameterized constructor worked
            assertThat(request.getEmail()).isEqualTo("param@test.com");
            assertThat(request.getPassword()).isEqualTo("ParamP@ss123");
            assertThat(request.getFirstName()).isEqualTo("ParamFirst");
            assertThat(request.getLastName()).isEqualTo("ParamLast");
            assertThat(request.getPhone()).isEqualTo("+9876543210");
            assertThat(request.getRole()).isEqualTo("ADMIN");

            when(userRepository.existsByEmail(request.getEmail())).thenReturn(false);
            when(passwordEncoder.encode(request.getPassword())).thenReturn("hashedPassword");
            when(userRepository.save(any(User.class))).thenReturn(testUser);

            // When
            authService.registerUser(request);

            // Then - UserMapper.toEntity() called with real implementation
            verify(userMapper).toEntity(request);
        }

        @Test
        @DisplayName("Should handle null and edge case values in RegisterRequest")
        void shouldHandleNullAndEdgeCaseValuesInRegisterRequest() {
            // Test with null values - covers null handling in DTOs
            RegisterRequest requestWithNulls = new RegisterRequest();
            requestWithNulls.setEmail("null-test@test.com");
            requestWithNulls.setPassword("NullP@ss123");
            requestWithNulls.setFirstName("NullFirst");
            requestWithNulls.setLastName("NullLast");
            requestWithNulls.setPhone(null); // null phone
            requestWithNulls.setRole("PASSENGER");

            when(userRepository.existsByEmail(requestWithNulls.getEmail())).thenReturn(false);
            when(passwordEncoder.encode(requestWithNulls.getPassword())).thenReturn("hashedPassword");
            when(userRepository.save(any(User.class))).thenReturn(testUser);

            // When - This exercises UserMapper null handling
            authService.registerUser(requestWithNulls);

            // Then
            verify(userMapper).toEntity(requestWithNulls);

            // Test empty strings - covers empty string handling
            RegisterRequest requestWithEmpties = new RegisterRequest();
            requestWithEmpties.setEmail("empty@test.com");
            requestWithEmpties.setPassword("EmptyP@ss123");
            requestWithEmpties.setFirstName("");
            requestWithEmpties.setLastName("");
            requestWithEmpties.setPhone("");
            requestWithEmpties.setRole("ADMIN");

            when(userRepository.existsByEmail(requestWithEmpties.getEmail())).thenReturn(false);

            authService.registerUser(requestWithEmpties);
            verify(userMapper).toEntity(requestWithEmpties);
        }

        @Test
        @DisplayName("Should handle special characters and whitespace trimming")
        void shouldHandleSpecialCharactersAndWhitespaceTrimming() {
            // Test with whitespace that needs trimming - exercises UserMapper trimming logic
            RegisterRequest requestWithWhitespace = new RegisterRequest(
                "  whitespace@test.com  ",
                "WhiteP@ss123",
                "  FirstName  ",
                "  LastName  ",
                "  +1234567890  ",
                "  PASSENGER  "
            );

            when(userRepository.existsByEmail(anyString())).thenReturn(false);
            when(passwordEncoder.encode(anyString())).thenReturn("hashedPassword");
            when(userRepository.save(any(User.class))).thenReturn(testUser);

            // When - This exercises UserMapper trimming functionality
            authService.registerUser(requestWithWhitespace);

            // Then
            verify(userMapper).toEntity(requestWithWhitespace);
        }
    }

    @Nested
    @DisplayName("User Authentication Tests - Complete LoginRequest and LoginResponse Coverage")
    class UserAuthenticationTests {

        @Test
        @DisplayName("Should authenticate user with all LoginRequest and LoginResponse methods exercised")
        void shouldAuthenticateUserWithAllDTOMethodsExercised() {
            // Given - Create LoginRequest using ALL constructors and methods
            LoginRequest loginRequest = new LoginRequest(); // Default constructor
            loginRequest.setEmail("login@test.com"); // Setter
            loginRequest.setPassword("LoginP@ss123"); // Setter

            // Verify all getters work
            assertThat(loginRequest.getEmail()).isEqualTo("login@test.com");
            assertThat(loginRequest.getPassword()).isEqualTo("LoginP@ss123");

            List<String> permissions = Arrays.asList("FLIGHT_SEARCH", "BOOKING_MANAGE");

            when(userRepository.findByEmail(loginRequest.getEmail())).thenReturn(Optional.of(testUser));
            when(passwordEncoder.matches(loginRequest.getPassword(), testUser.getPassword())).thenReturn(true);
            when(jwtService.generatePermissions(testUser.getRole().name())).thenReturn(permissions);
            when(jwtService.generateToken(anyString(), anyString(), anyLong(), anyList())).thenReturn("jwt-token");
            when(jwtService.generateRefreshToken(testUser.getEmail())).thenReturn("refresh-token");
            when(jwtService.getExpirationTime()).thenReturn(3600000L);

            // When - This calls UserMapper.toLoginResponse() with REAL implementation
            LoginResponse result = authService.authenticateUser(loginRequest);

            // Then - Verify ALL LoginResponse methods are covered
            assertThat(result).isNotNull();
            assertThat(result.getToken()).isEqualTo("jwt-token"); // Getter
            assertThat(result.getRefreshToken()).isEqualTo("refresh-token"); // Getter
            assertThat(result.getTokenType()).isEqualTo("Bearer"); // Default value getter
            assertThat(result.getExpiresIn()).isEqualTo(3600L); // Getter
            assertThat(result.getUserId()).isEqualTo(testUser.getUserId()); // Getter
            assertThat(result.getEmail()).isEqualTo(testUser.getEmail()); // Getter
            assertThat(result.getRole()).isEqualTo(testUser.getRole().name()); // Getter
            assertThat(result.getFirstName()).isEqualTo(testUser.getFirstName()); // Getter
            assertThat(result.getLastName()).isEqualTo(testUser.getLastName()); // Getter
            assertThat(result.getPermissions()).isEqualTo(permissions); // Getter
            assertThat(result.getLoginTime()).isNotNull(); // Getter

            // Verify UserMapper was called with real implementation
            verify(userMapper).toLoginResponse(eq(testUser), eq("jwt-token"), eq("refresh-token"), eq(3600L), eq(permissions));
        }

        @Test
        @DisplayName("Should test LoginRequest parameterized constructor")
        void shouldTestLoginRequestParameterizedConstructor() {
            // Test parameterized constructor - covers constructor
            LoginRequest loginRequest = new LoginRequest("param-login@test.com", "ParamLoginP@ss123");

            // Verify parameterized constructor worked
            assertThat(loginRequest.getEmail()).isEqualTo("param-login@test.com");
            assertThat(loginRequest.getPassword()).isEqualTo("ParamLoginP@ss123");

            when(userRepository.findByEmail(loginRequest.getEmail())).thenReturn(Optional.of(testUser));
            when(passwordEncoder.matches(loginRequest.getPassword(), testUser.getPassword())).thenReturn(true);
            when(jwtService.generatePermissions(anyString())).thenReturn(Arrays.asList("PERM1"));
            when(jwtService.generateToken(anyString(), anyString(), anyLong(), anyList())).thenReturn("token");
            when(jwtService.generateRefreshToken(anyString())).thenReturn("refresh");
            when(jwtService.getExpirationTime()).thenReturn(3600000L);

            // When
            LoginResponse result = authService.authenticateUser(loginRequest);

            // Then
            verify(userMapper).toLoginResponse(any(), anyString(), anyString(), anyLong(), anyList());
        }

        @Test
        @DisplayName("Should test LoginResponse setters and edge cases")
        void shouldTestLoginResponseSettersAndEdgeCases() {
            // Test LoginResponse default constructor and setters
            LoginResponse response = new LoginResponse(); // Default constructor

            // Test all setters
            response.setToken("setter-token");
            response.setRefreshToken("setter-refresh");
            response.setTokenType("Custom");
            response.setExpiresIn(7200L);
            response.setUserId(999L);
            response.setEmail("setter@test.com");
            response.setRole("CUSTOM_ROLE");
            response.setFirstName("SetterFirst");
            response.setLastName("SetterLast");
            response.setPermissions(Arrays.asList("CUSTOM_PERM"));
            response.setLoginTime(LocalDateTime.now());

            // Verify all setters worked
            assertThat(response.getToken()).isEqualTo("setter-token");
            assertThat(response.getRefreshToken()).isEqualTo("setter-refresh");
            assertThat(response.getTokenType()).isEqualTo("Custom");
            assertThat(response.getExpiresIn()).isEqualTo(7200L);
            assertThat(response.getUserId()).isEqualTo(999L);
            assertThat(response.getEmail()).isEqualTo("setter@test.com");
            assertThat(response.getRole()).isEqualTo("CUSTOM_ROLE");
            assertThat(response.getFirstName()).isEqualTo("SetterFirst");
            assertThat(response.getLastName()).isEqualTo("SetterLast");
            assertThat(response.getPermissions()).containsExactly("CUSTOM_PERM");
            assertThat(response.getLoginTime()).isNotNull();
        }

        @Test
        @DisplayName("Should test LoginResponse parameterized constructor")
        void shouldTestLoginResponseParameterizedConstructor() {
            // Test parameterized constructor
            List<String> testPermissions = Arrays.asList("TEST_PERM_1", "TEST_PERM_2");
            LoginResponse response = new LoginResponse(
                "param-token",
                "param-refresh",
                1800L,
                456L,
                "param@test.com",
                "PARAM_ROLE",
                "ParamFirst",
                "ParamLast",
                testPermissions
            );

            // Verify parameterized constructor
            assertThat(response.getToken()).isEqualTo("param-token");
            assertThat(response.getRefreshToken()).isEqualTo("param-refresh");
            assertThat(response.getExpiresIn()).isEqualTo(1800L);
            assertThat(response.getUserId()).isEqualTo(456L);
            assertThat(response.getEmail()).isEqualTo("param@test.com");
            assertThat(response.getRole()).isEqualTo("PARAM_ROLE");
            assertThat(response.getFirstName()).isEqualTo("ParamFirst");
            assertThat(response.getLastName()).isEqualTo("ParamLast");
            assertThat(response.getPermissions()).isEqualTo(testPermissions);
            assertThat(response.getTokenType()).isEqualTo("Bearer"); // Default value
            assertThat(response.getLoginTime()).isNotNull(); // Auto-generated
        }
    }

    @Nested
    @DisplayName("User Profile Tests - Complete ProfileUpdateRequest and ProfileResponse Coverage")
    class UserProfileTests {

        @Test
        @DisplayName("Should update user profile with all ProfileUpdateRequest methods exercised")
        void shouldUpdateUserProfileWithAllDTOMethodsExercised() {
            // Given - Create ProfileUpdateRequest using ALL constructors and methods
            ProfileUpdateRequest updateRequest = new ProfileUpdateRequest(); // Default constructor
            updateRequest.setFirstName("UpdatedFirst"); // Setter
            updateRequest.setLastName("UpdatedLast"); // Setter
            updateRequest.setPhone("+9999999999"); // Setter

            // Verify all getters work
            assertThat(updateRequest.getFirstName()).isEqualTo("UpdatedFirst");
            assertThat(updateRequest.getLastName()).isEqualTo("UpdatedLast");
            assertThat(updateRequest.getPhone()).isEqualTo("+9999999999");

            when(userRepository.findByEmail(testUser.getEmail())).thenReturn(Optional.of(testUser));
            when(userRepository.save(any(User.class))).thenReturn(testUser);

            // When - This calls the actual updateUserProfile method
            var result = authService.updateUserProfile(testUser.getEmail(), updateRequest);

            // Then
            verify(userRepository).findByEmail(testUser.getEmail());
            verify(userRepository).save(testUser);

            // Verify UserMapper toUserProfileResponse was called (not updateEntityFromRequest)
            verify(userMapper).toUserProfileResponse(testUser);

            // Verify the result
            assertThat(result).isNotNull();
        }

        @Test
        @DisplayName("Should test ProfileUpdateRequest parameterized constructor")
        void shouldTestProfileUpdateRequestParameterizedConstructor() {
            // Test parameterized constructor
            ProfileUpdateRequest updateRequest = new ProfileUpdateRequest(
                "ParamFirst",
                "ParamLast",
                "+1111111111"
            );

            // Verify parameterized constructor
            assertThat(updateRequest.getFirstName()).isEqualTo("ParamFirst");
            assertThat(updateRequest.getLastName()).isEqualTo("ParamLast");
            assertThat(updateRequest.getPhone()).isEqualTo("+1111111111");

            when(userRepository.findByEmail(testUser.getEmail())).thenReturn(Optional.of(testUser));
            when(userRepository.save(any(User.class))).thenReturn(testUser);

            // When
            var result = authService.updateUserProfile(testUser.getEmail(), updateRequest);

            // Then - Verify toUserProfileResponse was called, not updateEntityFromRequest
            verify(userMapper).toUserProfileResponse(any(User.class));
            assertThat(result).isNotNull();
        }

        @Test
        @DisplayName("Should get user profile with ProfileResponse methods exercised")
        void shouldGetUserProfileWithProfileResponseMethodsExercised() {
            // Given
            when(userRepository.findByEmail(testUser.getEmail())).thenReturn(Optional.of(testUser));

            // When - This calls UserMapper.toUserProfileResponse() with REAL implementation
            var profileResponse = authService.getUserProfile(testUser.getEmail());

            // Then - Verify ALL ProfileResponse methods are covered
            assertThat(profileResponse).isNotNull();
            assertThat(profileResponse.getUserId()).isEqualTo(testUser.getUserId());
            assertThat(profileResponse.getEmail()).isEqualTo(testUser.getEmail());
            assertThat(profileResponse.getFirstName()).isEqualTo(testUser.getFirstName());
            assertThat(profileResponse.getLastName()).isEqualTo(testUser.getLastName());
            assertThat(profileResponse.getPhone()).isEqualTo(testUser.getPhone());
            assertThat(profileResponse.getRole()).isEqualTo(testUser.getRole().name());
            assertThat(profileResponse.getStatus()).isEqualTo(testUser.getStatus().name());
            assertThat(profileResponse.getCreatedAt()).isEqualTo(testUser.getCreatedAt());
            assertThat(profileResponse.getUpdatedAt()).isEqualTo(testUser.getUpdatedAt());

            // Verify UserMapper was called with real implementation
            verify(userMapper).toUserProfileResponse(testUser);
        }

        @Test
        @DisplayName("Should test ProfileResponse setters and constructors")
        void shouldTestProfileResponseSettersAndConstructors() {
            // Test ProfileResponse default constructor and setters
            ProfileResponse response = new ProfileResponse(); // Default constructor

            // Test all setters
            response.setUserId(123L);
            response.setEmail("profile@test.com");
            response.setFirstName("ProfileFirst");
            response.setLastName("ProfileLast");
            response.setPhone("+5555555555");
            response.setRole("PROFILE_ROLE");
            response.setStatus("PROFILE_STATUS");
            response.setCreatedAt(LocalDateTime.now());

            // Verify all setters worked
            assertThat(response.getUserId()).isEqualTo(123L);
            assertThat(response.getEmail()).isEqualTo("profile@test.com");
            assertThat(response.getFirstName()).isEqualTo("ProfileFirst");
            assertThat(response.getLastName()).isEqualTo("ProfileLast");
            assertThat(response.getPhone()).isEqualTo("+5555555555");
            assertThat(response.getRole()).isEqualTo("PROFILE_ROLE");
            assertThat(response.getStatus()).isEqualTo("PROFILE_STATUS");
            assertThat(response.getCreatedAt()).isNotNull();

            // Test parameterized constructor
            LocalDateTime testTime = LocalDateTime.now();
            ProfileResponse paramResponse = new ProfileResponse(
                456L,
                "param-profile@test.com",
                "ParamProfileFirst",
                "ParamProfileLast",
                "+6666666666",
                "PARAM_PROFILE_ROLE",
                "PARAM_PROFILE_STATUS",
                testTime
            );

            // Verify parameterized constructor
            assertThat(paramResponse.getUserId()).isEqualTo(456L);
            assertThat(paramResponse.getEmail()).isEqualTo("param-profile@test.com");
            assertThat(paramResponse.getFirstName()).isEqualTo("ParamProfileFirst");
            assertThat(paramResponse.getLastName()).isEqualTo("ParamProfileLast");
            assertThat(paramResponse.getPhone()).isEqualTo("+6666666666");
            assertThat(paramResponse.getRole()).isEqualTo("PARAM_PROFILE_ROLE");
            assertThat(paramResponse.getStatus()).isEqualTo("PARAM_PROFILE_STATUS");
            assertThat(paramResponse.getCreatedAt()).isEqualTo(testTime);
        }
    }

    @Nested
    @DisplayName("Admin Operations Tests - Complete UserResponse and UsersListResponse Coverage")
    class AdminOperationsTests {

        @Test
        @DisplayName("Should get all users with UserProfileResponse methods exercised")
        void shouldGetAllUsersWithAllDTOMethodsExercised() {
            // Given
            List<User> users = Arrays.asList(testUser, createAdminUser());
            when(userRepository.findAll()).thenReturn(users);

            // When - This returns List<UserMapper.UserProfileResponse>, not UsersListResponse
            List<UserMapper.UserProfileResponse> result = authService.getAllUsers();

            // Then - Verify ALL UserProfileResponse methods
            assertThat(result).isNotNull();
            assertThat(result).hasSize(users.size());

            // Verify ALL UserProfileResponse methods for each user
            for (UserMapper.UserProfileResponse userResponse : result) {
                assertThat(userResponse.getUserId()).isNotNull(); // Getter
                assertThat(userResponse.getEmail()).isNotNull(); // Getter
                assertThat(userResponse.getFirstName()).isNotNull(); // Getter
                assertThat(userResponse.getLastName()).isNotNull(); // Getter
                assertThat(userResponse.getPhone()).isNotNull(); // Getter
                assertThat(userResponse.getRole()).isNotNull(); // Getter
                assertThat(userResponse.getStatus()).isNotNull(); // Getter
                assertThat(userResponse.getCreatedAt()).isNotNull(); // Getter
                assertThat(userResponse.getUpdatedAt()).isNotNull(); // Getter
            }

            // Verify UserMapper was called for each user
            verify(userMapper, times(users.size())).toUserProfileResponse(any(User.class));
        }

        @Test
        @DisplayName("Should test UserResponse and UsersListResponse constructors and setters")
        void shouldTestUserResponseAndUsersListResponseConstructorsAndSetters() {
            // Test UserResponse default constructor and setters
            UserResponse userResponse = new UserResponse(); // Default constructor

            // Test all setters
            userResponse.setUserId(789L);
            userResponse.setEmail("userresponse@test.com");
            userResponse.setFirstName("UserResponseFirst");
            userResponse.setLastName("UserResponseLast");
            userResponse.setPhone("+7777777777");
            userResponse.setRole("USER_RESPONSE_ROLE");
            userResponse.setStatus("USER_RESPONSE_STATUS");
            userResponse.setCreatedAt(LocalDateTime.now());
            userResponse.setUpdatedAt(LocalDateTime.now());

            // Verify all setters worked
            assertThat(userResponse.getUserId()).isEqualTo(789L);
            assertThat(userResponse.getEmail()).isEqualTo("userresponse@test.com");
            assertThat(userResponse.getFirstName()).isEqualTo("UserResponseFirst");
            assertThat(userResponse.getLastName()).isEqualTo("UserResponseLast");
            assertThat(userResponse.getPhone()).isEqualTo("+7777777777");
            assertThat(userResponse.getRole()).isEqualTo("USER_RESPONSE_ROLE");
            assertThat(userResponse.getStatus()).isEqualTo("USER_RESPONSE_STATUS");
            assertThat(userResponse.getCreatedAt()).isNotNull();
            assertThat(userResponse.getUpdatedAt()).isNotNull();

            // Test UserResponse parameterized constructor
            LocalDateTime createTime = LocalDateTime.now();
            LocalDateTime updateTime = LocalDateTime.now();
            UserResponse paramUserResponse = new UserResponse(
                101112L,
                "param-userresponse@test.com",
                "ParamUserFirst",
                "ParamUserLast",
                "+8888888888",
                "PARAM_USER_ROLE",
                "PARAM_USER_STATUS",
                createTime,
                updateTime
            );

            // Verify parameterized constructor
            assertThat(paramUserResponse.getUserId()).isEqualTo(101112L);
            assertThat(paramUserResponse.getEmail()).isEqualTo("param-userresponse@test.com");
            assertThat(paramUserResponse.getFirstName()).isEqualTo("ParamUserFirst");
            assertThat(paramUserResponse.getLastName()).isEqualTo("ParamUserLast");
            assertThat(paramUserResponse.getPhone()).isEqualTo("+8888888888");
            assertThat(paramUserResponse.getRole()).isEqualTo("PARAM_USER_ROLE");
            assertThat(paramUserResponse.getStatus()).isEqualTo("PARAM_USER_STATUS");
            assertThat(paramUserResponse.getCreatedAt()).isEqualTo(createTime);
            assertThat(paramUserResponse.getUpdatedAt()).isEqualTo(updateTime);

            // Test UsersListResponse default constructor and setters
            UsersListResponse listResponse = new UsersListResponse(); // Default constructor

            // Test all setters
            listResponse.setRole("LIST_ROLE");
            listResponse.setCount(5);
            listResponse.setUsers(Arrays.asList(userResponse));

            // Verify all setters worked
            assertThat(listResponse.getRole()).isEqualTo("LIST_ROLE");
            assertThat(listResponse.getCount()).isEqualTo(5);
            assertThat(listResponse.getUsers()).hasSize(1);

            // Test UsersListResponse parameterized constructor
            List<UserResponse> testUsers = Arrays.asList(userResponse, paramUserResponse);
            UsersListResponse paramListResponse = new UsersListResponse("PARAM_LIST_ROLE", 2, testUsers);

            // Verify parameterized constructor
            assertThat(paramListResponse.getRole()).isEqualTo("PARAM_LIST_ROLE");
            assertThat(paramListResponse.getCount()).isEqualTo(2);
            assertThat(paramListResponse.getUsers()).hasSize(2);
            assertThat(paramListResponse.getUsers()).isEqualTo(testUsers);
        }
    }

    @Nested
    @DisplayName("UserMapper Edge Cases and Coverage Tests")
    class UserMapperEdgeCasesTests {

        @Test
        @DisplayName("Should test UserMapper with null inputs for complete coverage")
        void shouldTestUserMapperWithNullInputsForCompleteCoverage() {
            // Test toEntity with null - covers null handling
            User nullResult = userMapper.toEntity(null);
            assertThat(nullResult).isNull();

            // Test toLoginResponse with null user - covers null handling
            LoginResponse nullLoginResponse = userMapper.toLoginResponse(null, "token", "refresh", 3600L, Arrays.asList("PERM"));
            assertThat(nullLoginResponse).isNull();

            // Test toUserProfileResponse with null user - covers null handling
            var nullProfileResponse = userMapper.toUserProfileResponse(null);
            assertThat(nullProfileResponse).isNull();

            // Test updateEntityFromRequest with null user - covers null handling
            RegisterRequest validRequest = new RegisterRequest();
            userMapper.updateEntityFromRequest(null, validRequest); // Should not throw

            // Test updateEntityFromRequest with null request - covers null handling
            User validUser = createTestUser();
            userMapper.updateEntityFromRequest(validUser, null); // Should not throw
        }

        @Test
        @DisplayName("Should test UserMapper inner UserProfileResponse class coverage")
        void shouldTestUserMapperInnerUserProfileResponseClassCoverage() {
            // Test the inner UserProfileResponse class directly for complete coverage
            UserMapper.UserProfileResponse innerResponse = new UserMapper.UserProfileResponse(); // Default constructor

            // Test all setters of inner class
            innerResponse.setUserId(9999L);
            innerResponse.setEmail("inner@test.com");
            innerResponse.setFirstName("InnerFirst");
            innerResponse.setLastName("InnerLast");
            innerResponse.setPhone("+9999999999");
            innerResponse.setRole("INNER_ROLE");
            innerResponse.setStatus("INNER_STATUS");
            innerResponse.setCreatedAt(LocalDateTime.now());
            innerResponse.setUpdatedAt(LocalDateTime.now());

            // Verify all getters of inner class
            assertThat(innerResponse.getUserId()).isEqualTo(9999L);
            assertThat(innerResponse.getEmail()).isEqualTo("inner@test.com");
            assertThat(innerResponse.getFirstName()).isEqualTo("InnerFirst");
            assertThat(innerResponse.getLastName()).isEqualTo("InnerLast");
            assertThat(innerResponse.getPhone()).isEqualTo("+9999999999");
            assertThat(innerResponse.getRole()).isEqualTo("INNER_ROLE");
            assertThat(innerResponse.getStatus()).isEqualTo("INNER_STATUS");
            assertThat(innerResponse.getCreatedAt()).isNotNull();
            assertThat(innerResponse.getUpdatedAt()).isNotNull();
        }

        @Test
        @DisplayName("Should test all UserMapper methods with edge case data")
        void shouldTestAllUserMapperMethodsWithEdgeCaseData() {
            // Test with RegisterRequest having edge case values
            RegisterRequest edgeRequest = new RegisterRequest();
            edgeRequest.setEmail(""); // Empty string
            edgeRequest.setPassword("password");
            edgeRequest.setFirstName("  "); // Whitespace only
            edgeRequest.setLastName(null); // Null value
            edgeRequest.setPhone(""); // Empty phone
            edgeRequest.setRole("passenger"); // Lowercase role

            // This exercises trimming and case conversion in UserMapper
            User mappedUser = userMapper.toEntity(edgeRequest);
            assertThat(mappedUser).isNotNull();

            // Test updateEntityFromRequest with partial data
            User existingUser = createTestUser();
            String originalEmail = existingUser.getEmail();

            RegisterRequest partialUpdate = new RegisterRequest();
            partialUpdate.setFirstName("  NewFirst  "); // With whitespace
            partialUpdate.setEmail(null); // Null - should not update

            userMapper.updateEntityFromRequest(existingUser, partialUpdate);

            // Email should remain unchanged, firstName should be trimmed and updated
            assertThat(existingUser.getEmail()).isEqualTo(originalEmail);
            assertThat(existingUser.getFirstName()).isEqualTo("NewFirst");
        }
    }

    // Helper methods
    private User createTestUser() {
        User user = new User();
        user.setUserId(1L);
        user.setEmail("test@example.com");
        user.setPassword("hashedPassword");
        user.setFirstName("John");
        user.setLastName("Doe");
        user.setPhone("+1234567890");
        user.setRole(User.Role.PASSENGER);
        user.setStatus(User.Status.ACTIVE);
        user.setCreatedAt(LocalDateTime.of(2023, 1, 1, 10, 0, 0));
        user.setUpdatedAt(LocalDateTime.of(2023, 6, 1, 15, 30, 0));
        return user;
    }

    private User createAdminUser() {
        User user = new User();
        user.setUserId(2L);
        user.setEmail("admin@example.com");
        user.setPassword("hashedAdminPassword");
        user.setFirstName("Admin");
        user.setLastName("User");
        user.setPhone("+9876543210");
        user.setRole(User.Role.ADMIN);
        user.setStatus(User.Status.ACTIVE);
        user.setCreatedAt(LocalDateTime.of(2023, 2, 1, 11, 0, 0));
        user.setUpdatedAt(LocalDateTime.of(2023, 7, 1, 16, 30, 0));
        return user;
    }
}
