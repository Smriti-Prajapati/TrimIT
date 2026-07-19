package com.trimit.app.controller;

import com.trimit.app.dto.request.LoginRequest;
import com.trimit.app.dto.request.RegisterRequest;
import com.trimit.app.dto.response.AuthResponse;
import com.trimit.app.dto.response.UserResponse;
import com.trimit.app.security.AuthenticatedUser;
import com.trimit.app.service.AuthService;
import com.trimit.app.util.RequestContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication")
public class AuthController {

    private final AuthService authService;
    private final RequestContext requestContext;

    public AuthController(AuthService authService, RequestContext requestContext) {
        this.authService = authService;
        this.requestContext = requestContext;
    }

    @PostMapping("/register")
    @Operation(summary = "Register a new account")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(201).body(authService.register(request));
    }

    @PostMapping("/login")
    @Operation(summary = "Login with email and password")
    public ResponseEntity<AuthResponse> login(
        @Valid @RequestBody LoginRequest request,
        HttpServletRequest httpRequest
    ) {
        String ip = requestContext.extractIp(httpRequest);
        return ResponseEntity.ok(authService.login(request, ip));
    }

    @GetMapping("/me")
    @Operation(summary = "Get current authenticated user")
    public ResponseEntity<UserResponse> me(@AuthenticatedUser String userId) {
        return ResponseEntity.ok(authService.getCurrentUser(userId));
    }
}
