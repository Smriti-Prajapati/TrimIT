package com.trimit.app.service;

import com.trimit.app.dto.request.LoginRequest;
import com.trimit.app.dto.request.RegisterRequest;
import com.trimit.app.entity.Role;
import com.trimit.app.entity.User;
import com.trimit.app.exception.BadRequestException;
import com.trimit.app.exception.ConflictException;
import com.trimit.app.mapper.UserMapper;
import com.trimit.app.repository.UserRepository;
import com.trimit.app.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock UserRepository userRepository;
    @Mock PasswordEncoder passwordEncoder;
    @Mock JwtService jwtService;
    @Mock UserMapper userMapper;
    @Mock RateLimiter rateLimiter;

    @InjectMocks AuthService authService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(UUID.randomUUID());
        testUser.setEmail("alice@example.com");
        testUser.setUsername("alice");
        testUser.setPasswordHash("hashed");
        testUser.setRole(Role.USER);
        testUser.setActive(true);
    }

    @Test
    void register_succeeds_with_unique_credentials() {
        var request = new RegisterRequest("alice@example.com", "alice", "Password1!", "Alice");
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(userRepository.existsByUsername(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("hashed");
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        when(jwtService.issue(any(), anyString(), anyString())).thenReturn("token");
        when(jwtService.getExpiryMs()).thenReturn(86400000L);

        var response = authService.register(request);

        assertThat(response.accessToken()).isEqualTo("token");
        assertThat(response.tokenType()).isEqualTo("Bearer");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void register_throws_when_email_already_exists() {
        var request = new RegisterRequest("alice@example.com", "alice", "Password1!", null);
        when(userRepository.existsByEmail("alice@example.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(request))
            .isInstanceOf(ConflictException.class)
            .hasMessageContaining("Email");
    }

    @Test
    void register_throws_when_username_taken() {
        var request = new RegisterRequest("new@example.com", "alice", "Password1!", null);
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(userRepository.existsByUsername("alice")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(request))
            .isInstanceOf(ConflictException.class)
            .hasMessageContaining("Username");
    }

    @Test
    void login_succeeds_with_valid_credentials() {
        var request = new LoginRequest("alice@example.com", "Password1!");
        when(userRepository.findByEmail("alice@example.com")).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches("Password1!", "hashed")).thenReturn(true);
        when(jwtService.issue(any(), anyString(), anyString())).thenReturn("token");
        when(jwtService.getExpiryMs()).thenReturn(86400000L);
        doNothing().when(rateLimiter).checkLogin(anyString());

        var response = authService.login(request, "127.0.0.1");

        assertThat(response.accessToken()).isEqualTo("token");
    }

    @Test
    void login_throws_for_wrong_password() {
        var request = new LoginRequest("alice@example.com", "wrongpass");
        when(userRepository.findByEmail("alice@example.com")).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches("wrongpass", "hashed")).thenReturn(false);
        doNothing().when(rateLimiter).checkLogin(anyString());

        assertThatThrownBy(() -> authService.login(request, "127.0.0.1"))
            .isInstanceOf(BadRequestException.class)
            .hasMessageContaining("Invalid credentials");
    }

    @Test
    void login_throws_for_inactive_account() {
        testUser.setActive(false);
        var request = new LoginRequest("alice@example.com", "Password1!");
        when(userRepository.findByEmail("alice@example.com")).thenReturn(Optional.of(testUser));
        doNothing().when(rateLimiter).checkLogin(anyString());

        assertThatThrownBy(() -> authService.login(request, "127.0.0.1"))
            .isInstanceOf(BadRequestException.class)
            .hasMessageContaining("deactivated");
    }

    @Test
    void login_throws_for_unknown_email() {
        var request = new LoginRequest("ghost@example.com", "Password1!");
        when(userRepository.findByEmail("ghost@example.com")).thenReturn(Optional.empty());
        doNothing().when(rateLimiter).checkLogin(anyString());

        assertThatThrownBy(() -> authService.login(request, "127.0.0.1"))
            .isInstanceOf(BadRequestException.class);
    }
}
