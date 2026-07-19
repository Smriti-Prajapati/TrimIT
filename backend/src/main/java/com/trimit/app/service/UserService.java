package com.trimit.app.service;

import com.trimit.app.dto.request.UpdateProfileRequest;
import com.trimit.app.dto.response.UserResponse;
import com.trimit.app.exception.BadRequestException;
import com.trimit.app.exception.ResourceNotFoundException;
import com.trimit.app.mapper.UserMapper;
import com.trimit.app.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, UserMapper userMapper) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.userMapper = userMapper;
    }

    @Transactional
    public UserResponse updateProfile(String userId, UpdateProfileRequest request) {
        var user = userRepository.findById(UUID.fromString(userId))
            .orElseThrow(() -> ResourceNotFoundException.forUser(userId));

        if (request.fullName() != null) {
            user.setFullName(request.fullName());
        }

        if (request.newPassword() != null && !request.newPassword().isBlank()) {
            if (request.currentPassword() == null || request.currentPassword().isBlank()) {
                throw new BadRequestException("Current password is required to set a new password");
            }
            if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
                throw new BadRequestException("Current password is incorrect");
            }
            user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        }

        return userMapper.toResponse(userRepository.save(user));
    }
}
