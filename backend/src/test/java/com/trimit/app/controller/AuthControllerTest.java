package com.trimit.app.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.trimit.app.config.SecurityConfig;
import com.trimit.app.dto.request.LoginRequest;
import com.trimit.app.dto.request.RegisterRequest;
import com.trimit.app.dto.response.AuthResponse;
import com.trimit.app.dto.response.UserResponse;
import com.trimit.app.security.JwtService;
import com.trimit.app.service.AuthService;
import com.trimit.app.util.RequestContext;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
@Import(SecurityConfig.class)
class AuthControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;

    @MockBean AuthService authService;
    @MockBean RequestContext requestContext;
    @MockBean JwtService jwtService;

    private UserResponse sampleUser() {
        return new UserResponse(UUID.randomUUID(), "alice@example.com", "alice", "Alice", "USER", true, Instant.now());
    }

    @Test
    void register_returns_201_for_valid_input() throws Exception {
        var req = new RegisterRequest("alice@example.com", "alice", "Password1!", "Alice");
        var authResp = AuthResponse.of("jwt-token", 86400000L, sampleUser());
        when(authService.register(any())).thenReturn(authResp);

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.accessToken").value("jwt-token"))
            .andExpect(jsonPath("$.tokenType").value("Bearer"));
    }

    @Test
    void register_returns_422_for_invalid_email() throws Exception {
        var req = new RegisterRequest("not-an-email", "alice", "Password1!", null);

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
            .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void login_returns_200_for_valid_credentials() throws Exception {
        var req = new LoginRequest("alice@example.com", "Password1!");
        var authResp = AuthResponse.of("jwt-token", 86400000L, sampleUser());
        when(requestContext.extractIp(any())).thenReturn("127.0.0.1");
        when(authService.login(any(), anyString())).thenReturn(authResp);

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.accessToken").isNotEmpty());
    }
}
