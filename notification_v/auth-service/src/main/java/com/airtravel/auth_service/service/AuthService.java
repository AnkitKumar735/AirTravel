package com.airtravel.auth_service.service;

import com.airtravel.auth_service.dto.*;
import com.airtravel.auth_service.entity.User;
import com.airtravel.auth_service.mapper.UserMapper;
import com.airtravel.auth_service.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Map;

/**
 * Authentication Service for Epic 1 - User Authentication and Management
 * Now properly uses UserMapper for all entity-DTO conversions
 */
@Service
@Transactional
public class AuthService implements AuthServiceInterface {

    private static final String USER_NOT_FOUND = "User not found with email: ";


    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    private final JwtService jwtService;

    private final UserMapper userMapper;

    @Autowired
    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService, UserMapper userMapper) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.userMapper = userMapper;
    }

    /**
     * Story 1.2.1: User Registration - Uses UserMapper
     */
    public void registerUser(RegisterRequest request) {
        // Validate email doesn't already exist
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email already exists");
        }

        // Use mapper to convert DTO to entity
        User user = userMapper.toEntity(request);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setStatus(User.Status.ACTIVE);

        userRepository.save(user);
    }

    /**
     * Story 1.1.1 & 1.1.2: JWT-based Authentication - Uses UserMapper
     */
    public LoginResponse authenticateUser(LoginRequest request) {
        // Find user by email
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new UsernameNotFoundException(USER_NOT_FOUND + request.getEmail()));

        // Verify password
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BadCredentialsException("Invalid credentials");
        }

        // Check if user is active
        if (user.getStatus() != User.Status.ACTIVE) {
            throw new IllegalArgumentException("User account is inactive");
        }

        // Generate JWT token with role-based permissions
        String role = user.getRole().name();
        List<String> permissions = jwtService.generatePermissions(role);
        String token = jwtService.generateToken(user.getEmail(), role, user.getUserId(), permissions);
        String refreshToken = jwtService.generateRefreshToken(user.getEmail());

        // Use mapper to convert to response DTO
        return userMapper.toLoginResponse(user, token, refreshToken, jwtService.getExpirationTime() / 1000, permissions);
    }

    /**
     * Get user profile information - Uses UserMapper
     */
    public UserMapper.UserProfileResponse getUserProfile(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException(USER_NOT_FOUND + email));

        // Use mapper to convert entity to DTO
        return userMapper.toUserProfileResponse(user);
    }

    /**
     * Update user profile - Uses UserMapper
     */
    public UserMapper.UserProfileResponse updateUserProfile(String email, ProfileUpdateRequest updateRequest) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException(USER_NOT_FOUND + email));

        // Update user fields directly since ProfileUpdateRequest doesn't match RegisterRequest
        user.setFirstName(updateRequest.getFirstName());
        user.setLastName(updateRequest.getLastName());
        user.setPhone(updateRequest.getPhone());

        User savedUser = userRepository.save(user);

        // Use mapper to convert to response DTO
        return userMapper.toUserProfileResponse(savedUser);
    }

    /**
     * Story 1.3.1: Admin-only operations - Get all users - Uses UserMapper
     */
    public List<UserMapper.UserProfileResponse> getAllUsers() {
        List<User> users = userRepository.findAll();
        return users.stream()
                .map(userMapper::toUserProfileResponse)
                .toList();
    }

    /**
     * Story 1.3.1: Admin-only operations - Get users by role - Uses UserMapper
     */
    public List<UserMapper.UserProfileResponse> getUsersByRole(User.Role role) {
        List<User> users = userRepository.findByRole(role);
        return users.stream()
                .map(userMapper::toUserProfileResponse)
                .toList();
    }

    /**
     * Story 1.3.1: Admin-only operations - Update user status - Uses UserMapper
     */
    public UserMapper.UserProfileResponse updateUserStatus(Long userId, User.Status status) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with ID: " + userId));

        user.setStatus(status);
        User savedUser = userRepository.save(user);

        // Use mapper to convert to response DTO
        return userMapper.toUserProfileResponse(savedUser);
    }

    /**
     * Refresh JWT token - Uses UserMapper
     */
    public LoginResponse refreshToken(String refreshToken) {
        if (Boolean.FALSE.equals(jwtService.isValidToken(refreshToken))) {
            throw new IllegalArgumentException("Invalid refresh token");
        }

        String email = jwtService.extractEmail(refreshToken);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException(USER_NOT_FOUND + email));

        String role = user.getRole().name();
        List<String> permissions = jwtService.generatePermissions(role);
        String newToken = jwtService.generateToken(user.getEmail(), role, user.getUserId(), permissions);

        // Use mapper to convert to response DTO
        return userMapper.toLoginResponse(user, newToken, refreshToken, jwtService.getExpirationTime() / 1000, permissions);
    }

    /**
     * Get user statistics for admin dashboard
     */
    public Map<String, Object> getUserStatistics() {
        long totalUsers = userRepository.count();
        long activeUsers = userRepository.countByStatus(User.Status.ACTIVE);
        long inactiveUsers = userRepository.countByStatus(User.Status.INACTIVE);
        long adminUsers = userRepository.countByRole(User.Role.ADMIN);
        long passengerUsers = userRepository.countByRole(User.Role.PASSENGER);

        return Map.of(
                "totalUsers", totalUsers,
                "activeUsers", activeUsers,
                "inactiveUsers", inactiveUsers,
                "adminUsers", adminUsers,
                "passengerUsers", passengerUsers,
                "lastUpdated", java.time.LocalDateTime.now().toString()
        );
    }
}
