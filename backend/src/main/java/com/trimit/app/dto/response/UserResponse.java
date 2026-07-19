package com.trimit.app.dto.response;

import java.time.Instant;
import java.util.UUID;

public record UserResponse(
    UUID id,
    String email,
    String username,
    String fullName,
    String role,
    boolean active,
    Instant createdAt
) {}
