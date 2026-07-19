package com.trimit.app.service;

import com.trimit.app.dto.request.LoginRequest;
import com.trimit.app.dto.request.RegisterRequest;
import com.trimit.app.dto.response.AuthResponse;
import com.trimit.app.dto.response.UserResponse;
import com.trimit.app.entity.User;
import com.trimit.app.exception.BadRequestException;
import com.trimit.app.exception.ConflictException;
import com.trimit.app.mapper.UserMapper;
import com.trimit.app.repository.UserRepository;
import com.trimit.app.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final UserMapper userMapper;
    private final RateLimiter rateLimiter;

    public AuthService(
        UserRepository users,
        PasswordEncoder passwordEncoder,
        JwtService jwtService,
        UserMapper userMapper,
        RateLimiter rateLimiter
    ) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.userMapper = userMapper;
        this.rateLimiter = rateLimiter;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (users.existsByEmail(request.email())) {
            throw new ConflictException("Email is already registered");
        }
        if (users.existsByUsername(request.username())) {
            throw new ConflictException("Username is already taken");
        }

        var user = new User();
        user.setEmail(request.email().toLowerCase().trim());
        user.setUsername(request.username().trim());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setFullName(request.fullName());

        users.save(user);

        String token = jwtService.issue(user.getId(), user.getEmail(), user.getRole().name());
        return AuthResponse.of(token, jwtService.getExpiryMs(), userMapper.toResponse(user));
    }

    public AuthResponse login(LoginRequest request, String clientIp) {
        rateLimiter.checkLogin(clientIp);

        var user = users.findByEmail(request.email().toLowerCase().trim())
            .orElseThrow(() -> new BadRequestException("Invalid credentials"));

        if (!user.isActive()) {
            throw new BadRequestException("Account is deactivated");
        }

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BadRequestException("Invalid credentials");
        }

        String token = jwtService.issue(user.getId(), user.getEmail(), user.getRole().name());
        return AuthResponse.of(token, jwtService.getExpiryMs(), userMapper.toResponse(user));
    }

    public UserResponse getCurrentUser(String userId) {
        var user = users.findById(java.util.UUID.fromString(userId))
            .orElseThrow(() -> new BadRequestException("User not found"));
        return userMapper.toResponse(user);
    }
}
