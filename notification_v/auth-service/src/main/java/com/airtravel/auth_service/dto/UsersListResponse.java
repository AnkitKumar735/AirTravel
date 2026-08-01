package com.airtravel.auth_service.dto;

import java.util.List;

/**
 * Users List Response DTO for admin operations
 */
public class UsersListResponse {

    private String role;
    private int count;
    private List<UserResponse> users;

    // Constructors
    public UsersListResponse() {}

    public UsersListResponse(String role, int count, List<UserResponse> users) {
        this.role = role;
        this.count = count;
        this.users = users;
    }

    // Getters and Setters
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public int getCount() { return count; }
    public void setCount(int count) { this.count = count; }

    public List<UserResponse> getUsers() { return users; }
    public void setUsers(List<UserResponse> users) { this.users = users; }
}
