package com.trimit.app.dto.response;

import java.time.Instant;
import java.util.UUID;

public record UrlResponse(
    UUID id,
    String originalUrl,
    String shortCode,
    String customAlias,
    String shortUrl,
    String title,
    String status,
    long totalClicks,
    Instant expiresAt,
    Instant lastAccessedAt,
    Instant createdAt,
    Instant updatedAt
) {}
