package com.trimit.app.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

import java.time.Instant;

public record CreateUrlRequest(
    @NotBlank @URL String originalUrl,
    @Size(max = 255) String title,
    @Size(min = 3, max = 30) @Pattern(regexp = "^[a-zA-Z0-9_-]+$") String customAlias,
    Instant expiresAt
) {}
