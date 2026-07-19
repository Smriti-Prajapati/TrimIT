package com.trimit.app.mapper;

import com.trimit.app.dto.response.UrlResponse;
import com.trimit.app.entity.ShortUrl;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class UrlMapper {

    private final String baseUrl;

    public UrlMapper(@Value("${trimit.base-url}") String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public UrlResponse toResponse(ShortUrl url) {
        return new UrlResponse(
            url.getId(),
            url.getOriginalUrl(),
            url.getShortCode(),
            url.getCustomAlias(),
            baseUrl + "/r/" + url.getShortCode(),
            url.getTitle(),
            url.getStatus().name(),
            url.getTotalClicks(),
            url.getExpiresAt(),
            url.getLastAccessedAt(),
            url.getCreatedAt(),
            url.getUpdatedAt()
        );
    }
}
