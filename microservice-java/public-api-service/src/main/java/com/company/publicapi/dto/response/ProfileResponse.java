package com.company.publicapi.dto.response;

import java.time.LocalDateTime;
import java.util.UUID;

public class ProfileResponse {

    private UUID id;
    private String email;
    private String fullName;
    private LocalDateTime createdAt;

    public ProfileResponse(UUID id, String email, String fullName,
                           LocalDateTime createdAt) {
        this.id = id;
        this.email = email;
        this.fullName = fullName;
        this.createdAt = createdAt;
    }

    public UUID getId() { return id; }
    public String getEmail() { return email; }
    public String getFullName() { return fullName; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}