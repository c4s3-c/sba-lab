package com.company.adminapi.dto.response;

import java.time.LocalDateTime;
import java.util.UUID;

import com.company.adminapi.domain.enums.Role;

public class UserResponse {

    private UUID id;
    private String email;
    private String fullName;
    private Role role;
    private boolean active;
    private LocalDateTime createdAt;

    public UserResponse(UUID id, String email, String fullName,
                        Role role, boolean active, LocalDateTime createdAt) {
        this.id = id;
        this.email = email;
        this.fullName = fullName;
        this.role = role;
        this.active = active;
        this.createdAt = createdAt;
    }

    public UUID getId() { return id; }
    public String getEmail() { return email; }
    public String getFullName() { return fullName; }
    public Role getRole() { return role; }
    public boolean isActive() { return active; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}