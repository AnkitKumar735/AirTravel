package com.airtravel.auth_service.mapper;

import com.airtravel.auth_service.dto.LoginResponse;
import com.airtravel.auth_service.dto.RegisterRequest;
import com.airtravel.auth_service.entity.User;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Mapper for User entity and DTOs
 */
@Component
public class UserMapper {

    /**
     * Convert RegisterRequest to User entity with proper string handling
     */
    public User toEntity(RegisterRequest request) {
        if (request == null) {
            return null;
        }

        User user = new User();
        user.setEmail(request.getEmail() != null ? request.getEmail().trim() : null);
        user.setFirstName(request.getFirstName() != null ? request.getFirstName().trim() : null);
        user.setLastName(request.getLastName() != null ? request.getLastName().trim() : null);
        user.setPhone(request.getPhone() != null ? request.getPhone().trim() : null);

        // Handle role conversion with case insensitivity and trimming
        if (request.getRole() != null) {
            String roleString = request.getRole().trim().toUpperCase();
            user.setRole(User.Role.valueOf(roleString));
        }

        user.setStatus(User.Status.ACTIVE);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());

        return user;
    }

    /**
     * Convert User entity to LoginResponse
     */
    public LoginResponse toLoginResponse(User user, String token, String refreshToken, Long expiresIn, List<String> permissions) {
        if (user == null) {
            return null;
        }

        return new LoginResponse(
                token,
                refreshToken,
                expiresIn,
                user.getUserId(),
                user.getEmail(),
                user.getRole().name(),
                user.getFirstName(),
                user.getLastName(),
                permissions
        );
    }

    /**
     * Convert User entity to UserProfileResponse
     */
    public UserProfileResponse toUserProfileResponse(User user) {
        if (user == null) {
            return null;
        }

        UserProfileResponse response = new UserProfileResponse();
        response.setUserId(user.getUserId());
        response.setEmail(user.getEmail());
        response.setFirstName(user.getFirstName());
        response.setLastName(user.getLastName());
        response.setPhone(user.getPhone());
        response.setRole(user.getRole().name()); // Convert enum to string
        response.setStatus(user.getStatus().name()); // Convert enum to string
        response.setCreatedAt(user.getCreatedAt());
        response.setUpdatedAt(user.getUpdatedAt());

        return response;
    }

    /**
     * Update existing User entity from RegisterRequest
     */
    public void updateEntityFromRequest(User user, RegisterRequest request) {
        if (user == null || request == null) {
            return;
        }

        user.setEmail(request.getEmail() != null ? request.getEmail().trim() : user.getEmail());
        user.setFirstName(request.getFirstName() != null ? request.getFirstName().trim() : user.getFirstName());
        user.setLastName(request.getLastName() != null ? request.getLastName().trim() : user.getLastName());
        user.setPhone(request.getPhone() != null ? request.getPhone().trim() : user.getPhone());

        if (request.getRole() != null) {
            String roleString = request.getRole().trim().toUpperCase();
            user.setRole(User.Role.valueOf(roleString));
        }

        user.setUpdatedAt(LocalDateTime.now());
    }

    /**
     * Inner class for UserProfileResponse DTO
     */
    public static class UserProfileResponse {
        private Long userId;
        private String email;
        private String firstName;
        private String lastName;
        private String phone;
        private String role; // String instead of enum
        private String status; // String instead of enum
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        // Default constructor
        public UserProfileResponse() {
            //not empty
        }

        // Getters and setters
        public Long getUserId() { return userId; }
        public void setUserId(Long userId) { this.userId = userId; }

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }

        public String getFirstName() { return firstName; }
        public void setFirstName(String firstName) { this.firstName = firstName; }

        public String getLastName() { return lastName; }
        public void setLastName(String lastName) { this.lastName = lastName; }

        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }

        public String getRole() { return role; }
        public void setRole(String role) { this.role = role; }

        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }

        public LocalDateTime getCreatedAt() { return createdAt; }
        public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

        public LocalDateTime getUpdatedAt() { return updatedAt; }
        public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    }
}
