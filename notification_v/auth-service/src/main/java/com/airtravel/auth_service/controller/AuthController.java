package com.airtravel.auth_service.controller;

import com.airtravel.auth_service.dto.*;
import com.airtravel.auth_service.mapper.UserMapper;
import com.airtravel.auth_service.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

/**
 * Authentication Controller for Epic 1 - User Authentication and Management
 * Now properly uses UserMapper for all DTO operations
 */
@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "Epic 1: User Authentication and Management APIs")
public class AuthController {

    private static final String MESSAGE = "message";
    private static final String SUCCESS = "success";

    private final AuthService authService;

    @Autowired
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * Story 1.2.1: User Registration
     */
    @PostMapping("/register")
    @Operation(summary = "Register new user", description = "Register a new user with ADMIN or PASSENGER role")
    public ResponseEntity<?> registerUser(@Valid @RequestBody RegisterRequest registerRequest) {
        try {
            authService.registerUser(registerRequest);
            return ResponseEntity.ok(Map.of(
                    SUCCESS, true,
                    MESSAGE, "User registered successfully",
                    "email", registerRequest.getEmail(),
                    "role", registerRequest.getRole()
            ));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of(
                    SUCCESS, false,
                    MESSAGE, e.getMessage()
            ));
        }
    }

    /**
     * Story 1.1.1 & 1.1.2: JWT-based Authentication
     */
    @PostMapping("/login")
    @Operation(summary = "User login", description = "Authenticate user and return JWT token")
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
        try {
            LoginResponse response = authService.authenticateUser(loginRequest);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                    SUCCESS, false,
                    MESSAGE, "Invalid credentials"
            ));
        }
    }

    /**
     * Refresh JWT token
     */
    @PostMapping("/refresh-token")
    @Operation(summary = "Refresh JWT token", description = "Generate new access token using refresh token")
    public ResponseEntity<?> refreshToken(@RequestBody Map<String, String> request) {
        try {
            String refreshToken = request.get("refreshToken");
            LoginResponse response = authService.refreshToken(refreshToken);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                    SUCCESS, false,
                    MESSAGE, "Invalid refresh token"
            ));
        }
    }

    /**
     * Get user profile - Uses UserMapper
     */
    @GetMapping("/profile")
    @Operation(summary = "Get user profile", description = "Get authenticated user's profile information")
    @PreAuthorize("hasRole('ADMIN') or hasRole('PASSENGER')")
    public ResponseEntity<?> getUserProfile(Authentication authentication) {
        try {
            UserMapper.UserProfileResponse profile = authService.getUserProfile(authentication.getName());
            return ResponseEntity.ok(profile);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    SUCCESS, false,
                    MESSAGE, e.getMessage()
            ));
        }
    }

    /**
     * Update user profile - Uses UserMapper
     */
    @PutMapping("/profile")
    @Operation(summary = "Update user profile", description = "Update authenticated user's profile information")
    @PreAuthorize("hasRole('ADMIN') or hasRole('PASSENGER')")
    public ResponseEntity<?> updateUserProfile(@Valid @RequestBody ProfileUpdateRequest updateRequest,
                                               Authentication authentication) {
        try {
            UserMapper.UserProfileResponse updatedProfile = authService.updateUserProfile(authentication.getName(), updateRequest);
            return ResponseEntity.ok(Map.of(
                    SUCCESS, true,
                    MESSAGE, "Profile updated successfully",
                    "profile", updatedProfile
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    SUCCESS, false,
                    MESSAGE, e.getMessage()
            ));
        }
    }

    /**
     * Story 1.3.1: Admin-only operations - Get all users - Uses UserMapper
     */
    @GetMapping("/users")
    @Operation(summary = "Get all users", description = "Admin-only: Get list of all users")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserMapper.UserProfileResponse>> getAllUsers() {
        List<UserMapper.UserProfileResponse> users = authService.getAllUsers();
        return ResponseEntity.ok(users);
    }

    /**
     * Story 1.3.1: Admin-only operations - Get users by role - Uses UserMapper
     */
    @GetMapping("/users/role/{role}")
    @Operation(summary = "Get users by role", description = "Admin-only: Get users filtered by specific role")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getUsersByRole(@PathVariable String role) {
        try {
            // Parse role enum from string
            String roleUpperCase = role.toUpperCase();
            if (!roleUpperCase.equals("ADMIN") && !roleUpperCase.equals("PASSENGER")) {
                throw new IllegalArgumentException("Invalid role. Use ADMIN or PASSENGER");
            }

            // Convert string to enum internally in service
            List<UserMapper.UserProfileResponse> users;
            if (roleUpperCase.equals("ADMIN")) {
                users = authService.getUsersByRole(com.airtravel.auth_service.entity.User.Role.ADMIN);
            } else {
                users = authService.getUsersByRole(com.airtravel.auth_service.entity.User.Role.PASSENGER);
            }

            return ResponseEntity.ok(Map.of(
                    "role", roleUpperCase,
                    "count", users.size(),
                    "users", users
            ));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of(
                    SUCCESS, false,
                    MESSAGE, e.getMessage()
            ));
        }
    }

    /**
     * Get only passengers - Uses UserMapper
     */
    @GetMapping("/passengers")
    @Operation(summary = "Get all passengers only", description = "Admin-only: Get list of PASSENGER role users only")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getAllPassengers() {
        List<UserMapper.UserProfileResponse> passengers = authService.getUsersByRole(com.airtravel.auth_service.entity.User.Role.PASSENGER);
        return ResponseEntity.ok(Map.of(
                "totalPassengers", passengers.size(),
                "passengers", passengers
        ));
    }

    /**
     * Get only admins - Uses UserMapper
     */
    @GetMapping("/admins")
    @Operation(summary = "Get all admins only", description = "Admin-only: Get list of ADMIN role users only")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getAllAdmins() {
        List<UserMapper.UserProfileResponse> admins = authService.getUsersByRole(com.airtravel.auth_service.entity.User.Role.ADMIN);
        return ResponseEntity.ok(Map.of(
                "totalAdmins", admins.size(),
                "admins", admins
        ));
    }

    /**
     * Story 1.3.1: Admin-only operations - Update user status - Uses UserMapper
     */
    @PutMapping("/users/{userId}/status")
    @Operation(summary = "Update user status", description = "Admin-only: Activate or deactivate user")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateUserStatus(@PathVariable Long userId,
                                              @RequestBody Map<String, String> request) {
        try {
            String statusString = request.get("status");
            String statusUpperCase = statusString.toUpperCase();
            if (!statusUpperCase.equals("ACTIVE") && !statusUpperCase.equals("INACTIVE")) {
                throw new IllegalArgumentException("Invalid status. Use ACTIVE or INACTIVE");
            }

            // Convert string to enum internally
            com.airtravel.auth_service.entity.User.Status status;
            if (statusUpperCase.equals("ACTIVE")) {
                status = com.airtravel.auth_service.entity.User.Status.ACTIVE;
            } else {
                status = com.airtravel.auth_service.entity.User.Status.INACTIVE;
            }

            UserMapper.UserProfileResponse updatedUser = authService.updateUserStatus(userId, status);

            return ResponseEntity.ok(Map.of(
                    SUCCESS, true,
                    MESSAGE, "User status updated successfully",
                    "user", updatedUser
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    SUCCESS, false,
                    MESSAGE, e.getMessage()
            ));
        }
    }

    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    @Operation(summary = "Health check", description = "Check if authentication service is running")
    public ResponseEntity<Map<String, String>> healthCheck() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "service", "Authentication Service",
                "timestamp", java.time.LocalDateTime.now().toString()
        ));
    }
}
