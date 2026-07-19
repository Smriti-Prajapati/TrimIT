package com.trimit.app.controller;

import com.trimit.app.dto.request.UpdateProfileRequest;
import com.trimit.app.dto.response.UserResponse;
import com.trimit.app.security.AuthenticatedUser;
import com.trimit.app.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@Tag(name = "Users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PutMapping("/me")
    @Operation(summary = "Update profile")
    public ResponseEntity<UserResponse> updateProfile(
        @Valid @RequestBody UpdateProfileRequest request,
        @AuthenticatedUser String userId
    ) {
        return ResponseEntity.ok(userService.updateProfile(userId, request));
    }
}
