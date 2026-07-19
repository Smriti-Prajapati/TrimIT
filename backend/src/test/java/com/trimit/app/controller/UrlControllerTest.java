package com.trimit.app.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.trimit.app.config.SecurityConfig;
import com.trimit.app.dto.request.CreateUrlRequest;
import com.trimit.app.dto.response.UrlResponse;
import com.trimit.app.security.JwtService;
import com.trimit.app.service.UrlService;
import com.trimit.app.util.QrCodeGenerator;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UrlController.class)
@Import(SecurityConfig.class)
class UrlControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;

    @MockBean UrlService urlService;
    @MockBean QrCodeGenerator qrCodeGenerator;
    @MockBean JwtService jwtService;

    @Test
    @WithMockUser
    void create_returns_201_with_valid_request() throws Exception {
        var request = new CreateUrlRequest("https://example.com", "Test", null, null);
        var urlId = UUID.randomUUID();
        var response = new UrlResponse(urlId, "https://example.com", "abc1234", null,
            "http://localhost:8080/r/abc1234", "Test", "ACTIVE", 0,
            null, null, Instant.now(), Instant.now());

        when(urlService.create(any(CreateUrlRequest.class), anyString())).thenReturn(response);

        mockMvc.perform(post("/api/urls")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.shortCode").value("abc1234"))
            .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    @WithMockUser
    void create_returns_422_for_invalid_url() throws Exception {
        var request = new CreateUrlRequest("not-a-url", null, null, null);

        mockMvc.perform(post("/api/urls")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void create_returns_401_without_auth() throws Exception {
        var request = new CreateUrlRequest("https://example.com", null, null, null);

        mockMvc.perform(post("/api/urls")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isUnauthorized());
    }
}
