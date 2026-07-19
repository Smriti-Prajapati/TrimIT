package com.trimit.app.service;

import com.trimit.app.dto.request.CreateUrlRequest;
import com.trimit.app.dto.request.UpdateUrlRequest;
import com.trimit.app.entity.ShortUrl;
import com.trimit.app.entity.UrlStatus;
import com.trimit.app.entity.User;
import com.trimit.app.exception.BadRequestException;
import com.trimit.app.exception.ConflictException;
import com.trimit.app.exception.ForbiddenException;
import com.trimit.app.mapper.UrlMapper;
import com.trimit.app.repository.ShortUrlRepository;
import com.trimit.app.repository.UserRepository;
import com.trimit.app.util.Base62;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UrlServiceTest {

    @Mock ShortUrlRepository urlRepository;
    @Mock UserRepository userRepository;
    @Mock Base62 base62;
    @Mock UrlMapper urlMapper;
    @Mock RateLimiter rateLimiter;

    UrlService urlService;

    private User owner;
    private ShortUrl existingUrl;
    private final String ownerId = UUID.randomUUID().toString();

    @BeforeEach
    void setUp() {
        urlService = new UrlService(urlRepository, userRepository, base62, urlMapper, rateLimiter, 7);

        owner = new User();
        owner.setId(UUID.fromString(ownerId));
        owner.setEmail("owner@example.com");

        existingUrl = new ShortUrl();
        existingUrl.setId(UUID.randomUUID());
        existingUrl.setUser(owner);
        existingUrl.setOriginalUrl("https://example.com");
        existingUrl.setShortCode("abc1234");
        existingUrl.setStatus(UrlStatus.ACTIVE);
    }

    @Test
    void create_generates_random_code_when_no_alias() {
        var request = new CreateUrlRequest("https://example.com", "Test", null, null);
        when(userRepository.findById(any())).thenReturn(Optional.of(owner));
        when(base62.randomCode(7)).thenReturn("abc1234");
        when(urlRepository.existsByShortCode("abc1234")).thenReturn(false);
        when(urlRepository.save(any())).thenReturn(existingUrl);
        doNothing().when(rateLimiter).checkUrlCreation(anyString());

        urlService.create(request, ownerId);

        verify(urlRepository).save(any(ShortUrl.class));
    }

    @Test
    void create_uses_custom_alias_when_provided() {
        var request = new CreateUrlRequest("https://example.com", null, "mylink", null);
        when(userRepository.findById(any())).thenReturn(Optional.of(owner));
        when(urlRepository.existsByCustomAlias("mylink")).thenReturn(false);
        when(urlRepository.existsByShortCode("mylink")).thenReturn(false);
        when(urlRepository.save(any())).thenReturn(existingUrl);
        doNothing().when(rateLimiter).checkUrlCreation(anyString());

        urlService.create(request, ownerId);

        verify(urlRepository, never()).findByShortCode(anyString());
    }

    @Test
    void create_throws_when_alias_taken() {
        var request = new CreateUrlRequest("https://example.com", null, "taken", null);
        when(userRepository.findById(any())).thenReturn(Optional.of(owner));
        when(urlRepository.existsByCustomAlias("taken")).thenReturn(true);
        doNothing().when(rateLimiter).checkUrlCreation(anyString());

        assertThatThrownBy(() -> urlService.create(request, ownerId))
            .isInstanceOf(ConflictException.class);
    }

    @Test
    void create_throws_for_past_expiry_date() {
        var past = Instant.now().minus(1, ChronoUnit.DAYS);
        var request = new CreateUrlRequest("https://example.com", null, null, past);
        when(userRepository.findById(any())).thenReturn(Optional.of(owner));
        doNothing().when(rateLimiter).checkUrlCreation(anyString());

        assertThatThrownBy(() -> urlService.create(request, ownerId))
            .isInstanceOf(BadRequestException.class)
            .hasMessageContaining("future");
    }

    @Test
    void delete_throws_when_not_owner() {
        String differentUser = UUID.randomUUID().toString();
        when(urlRepository.findById(existingUrl.getId())).thenReturn(Optional.of(existingUrl));

        assertThatThrownBy(() -> urlService.delete(existingUrl.getId(), differentUser))
            .isInstanceOf(ForbiddenException.class);
    }

    @Test
    void enable_throws_for_expired_url() {
        existingUrl.setExpiresAt(Instant.now().minus(1, ChronoUnit.HOURS));
        existingUrl.setStatus(UrlStatus.DISABLED);
        when(urlRepository.findById(existingUrl.getId())).thenReturn(Optional.of(existingUrl));

        assertThatThrownBy(() -> urlService.enable(existingUrl.getId(), ownerId))
            .isInstanceOf(BadRequestException.class)
            .hasMessageContaining("expired");
    }

    @Test
    void disable_changes_status_to_disabled() {
        when(urlRepository.findById(existingUrl.getId())).thenReturn(Optional.of(existingUrl));
        when(urlRepository.save(any())).thenReturn(existingUrl);

        urlService.disable(existingUrl.getId(), ownerId);

        verify(urlRepository).save(argThat(u -> u.getStatus() == UrlStatus.DISABLED));
    }
}
