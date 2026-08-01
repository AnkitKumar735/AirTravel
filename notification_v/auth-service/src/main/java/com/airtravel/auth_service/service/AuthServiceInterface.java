package com.airtravel.auth_service.service;

import com.airtravel.auth_service.dto.*;
import com.airtravel.auth_service.entity.User;
import com.airtravel.auth_service.mapper.UserMapper;

import java.util.List;
import java.util.Map;

/**
 * Authentication Service Interface for Epic 1 - User Authentication and Management
 * Updated to use DTOs instead of entities for better separation of concerns
 */
public interface AuthServiceInterface {

    /**
     * Story 1.2.1: User Registration
     */
    void registerUser(RegisterRequest request);

    /**
     * Story 1.1.1 & 1.1.2: JWT-based Authentication
     */
    LoginResponse authenticateUser(LoginRequest request);

    /**
     * Get user profile information - Returns DTO
     */
    UserMapper.UserProfileResponse getUserProfile(String email);

    /**
     * Update user profile - Uses ProfileUpdateRequest and returns DTO
     */
    UserMapper.UserProfileResponse updateUserProfile(String email, ProfileUpdateRequest updateRequest);

    /**
     * Story 1.3.1: Admin-only operations - Get all users - Returns DTOs
     */
    List<UserMapper.UserProfileResponse> getAllUsers();

    /**
     * Story 1.3.1: Admin-only operations - Get users by role - Returns DTOs
     */
    List<UserMapper.UserProfileResponse> getUsersByRole(User.Role role);

    /**
     * Story 1.3.1: Admin-only operations - Update user status - Returns DTO
     */
    UserMapper.UserProfileResponse updateUserStatus(Long userId, User.Status status);

    /**
     * Refresh JWT token
     */
    LoginResponse refreshToken(String refreshToken);

    /**
     * Get user statistics for admin dashboard
     */
    Map<String, Object> getUserStatistics();
}
