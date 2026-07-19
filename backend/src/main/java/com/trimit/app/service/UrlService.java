package com.trimit.app.service;

import com.trimit.app.dto.request.CreateUrlRequest;
import com.trimit.app.dto.request.UpdateUrlRequest;
import com.trimit.app.dto.response.PagedResponse;
import com.trimit.app.dto.response.UrlResponse;
import com.trimit.app.entity.ShortUrl;
import com.trimit.app.entity.UrlStatus;
import com.trimit.app.exception.BadRequestException;
import com.trimit.app.exception.ConflictException;
import com.trimit.app.exception.ForbiddenException;
import com.trimit.app.exception.ResourceNotFoundException;
import com.trimit.app.mapper.UrlMapper;
import com.trimit.app.repository.ShortUrlRepository;
import com.trimit.app.repository.UserRepository;
import com.trimit.app.util.Base62;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
public class UrlService {

    private final ShortUrlRepository urlRepository;
    private final UserRepository userRepository;
    private final Base62 base62;
    private final UrlMapper urlMapper;
    private final RateLimiter rateLimiter;
    private final int shortCodeLength;

    public UrlService(
        ShortUrlRepository urlRepository,
        UserRepository userRepository,
        Base62 base62,
        UrlMapper urlMapper,
        RateLimiter rateLimiter,
        @Value("${trimit.short-code.length}") int shortCodeLength
    ) {
        this.urlRepository = urlRepository;
        this.userRepository = userRepository;
        this.base62 = base62;
        this.urlMapper = urlMapper;
        this.rateLimiter = rateLimiter;
        this.shortCodeLength = shortCodeLength;
    }

    @Transactional
    public UrlResponse create(CreateUrlRequest request, String userId) {
        rateLimiter.checkUrlCreation(userId);

        var user = userRepository.findById(UUID.fromString(userId))
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (request.expiresAt() != null && request.expiresAt().isBefore(Instant.now())) {
            throw new BadRequestException("Expiry date must be in the future");
        }

        String code = resolveShortCode(request.customAlias());

        var url = new ShortUrl();
        url.setUser(user);
        url.setOriginalUrl(request.originalUrl());
        url.setShortCode(code);
        url.setCustomAlias(request.customAlias());
        url.setTitle(request.title());
        url.setExpiresAt(request.expiresAt());

        var saved = urlRepository.save(url);
        return urlMapper.toResponse(saved);
    }

    private String resolveShortCode(String customAlias) {
        if (customAlias != null && !customAlias.isBlank()) {
            if (urlRepository.existsByCustomAlias(customAlias)) {
                throw new ConflictException("Custom alias '" + customAlias + "' is already taken");
            }
            return customAlias;
        }

        String code;
        int attempts = 0;
        do {
            code = base62.randomCode(shortCodeLength);
            attempts++;
            if (attempts > 10) throw new RuntimeException("Failed to generate a unique short code");
        } while (urlRepository.existsByShortCode(code));

        return code;
    }

    @Transactional
    @CacheEvict(value = "urls", key = "#result.shortCode()")
    public UrlResponse update(UUID urlId, UpdateUrlRequest request, String userId) {
        var url = findOwnedUrl(urlId, userId);

        if (request.originalUrl() != null) url.setOriginalUrl(request.originalUrl());
        if (request.title() != null) url.setTitle(request.title());
        if (request.expiresAt() != null) {
            if (request.expiresAt().isBefore(Instant.now())) {
                throw new BadRequestException("Expiry date must be in the future");
            }
            url.setExpiresAt(request.expiresAt());
        }

        return urlMapper.toResponse(urlRepository.save(url));
    }

    @Transactional
    @CacheEvict(value = "urls", key = "#result.shortCode()")
    public UrlResponse disable(UUID urlId, String userId) {
        var url = findOwnedUrl(urlId, userId);
        url.setStatus(UrlStatus.DISABLED);
        return urlMapper.toResponse(urlRepository.save(url));
    }

    @Transactional
    @CacheEvict(value = "urls", key = "#result.shortCode()")
    public UrlResponse enable(UUID urlId, String userId) {
        var url = findOwnedUrl(urlId, userId);
        if (url.isExpired()) {
            throw new BadRequestException("Cannot enable an expired URL");
        }
        url.setStatus(UrlStatus.ACTIVE);
        return urlMapper.toResponse(urlRepository.save(url));
    }

    @Transactional
    @CacheEvict(value = "urls", key = "#shortCode")
    public void delete(UUID urlId, String userId) {
        var url = findOwnedUrl(urlId, userId);
        urlRepository.delete(url);
    }

    @Cacheable(value = "urls", key = "#shortCode")
    public ShortUrl findByShortCode(String shortCode) {
        return urlRepository.findByShortCode(shortCode)
            .orElseThrow(() -> ResourceNotFoundException.forUrl(shortCode));
    }

    public PagedResponse<UrlResponse> listForUser(String userId, int page, int size, String sort) {
        var pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, sort));
        return PagedResponse.from(
            urlRepository.findByUserId(UUID.fromString(userId), pageable).map(urlMapper::toResponse)
        );
    }

    public PagedResponse<UrlResponse> search(String userId, String query, String status, int page, int size) {
        UrlStatus statusEnum = null;
        if (status != null && !status.isBlank()) {
            try {
                statusEnum = UrlStatus.valueOf(status.toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new BadRequestException("Invalid status: " + status);
            }
        }
        var pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return PagedResponse.from(
            urlRepository.searchByUser(UUID.fromString(userId), query, statusEnum, pageable).map(urlMapper::toResponse)
        );
    }

    public UrlResponse getById(UUID urlId, String userId) {
        return urlMapper.toResponse(findOwnedUrl(urlId, userId));
    }

    private ShortUrl findOwnedUrl(UUID urlId, String userId) {
        var url = urlRepository.findById(urlId)
            .orElseThrow(() -> ResourceNotFoundException.forUrl(urlId.toString()));
        if (!url.getUser().getId().toString().equals(userId)) {
            throw new ForbiddenException("You do not own this URL");
        }
        return url;
    }

    @Scheduled(fixedDelay = 60_000)
    @Transactional
    public void expireStaleUrls() {
        urlRepository.markExpiredUrls(Instant.now());
    }
}
