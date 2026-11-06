package com.example.pos.user;

import java.time.Instant;
import java.util.UUID;

public record UserResponse(UUID id, String username, Role role, boolean active, Instant createdAt) {
    static UserResponse from(AppUser u) {
        return new UserResponse(u.getId(), u.getUsername(), u.getRole(), u.isActive(), u.getCreatedAt());
    }
}