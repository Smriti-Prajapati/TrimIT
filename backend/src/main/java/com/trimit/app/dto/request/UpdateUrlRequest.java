package com.trimit.app.dto.request;

import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

import java.time.Instant;

public record UpdateUrlRequest(
    @URL String originalUrl,
    @Size(max = 255) String title,
    Instant expiresAt
) {}
