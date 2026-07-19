package com.trimit.app.dto.request;

import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(
    @Size(max = 100) String fullName,
    @Size(min = 8, max = 72) String currentPassword,
    @Size(min = 8, max = 72) String newPassword
) {}
