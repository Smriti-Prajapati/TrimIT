package com.trimit.app.service;

import com.trimit.app.entity.ShortUrl;
import com.trimit.app.entity.User;
import com.trimit.app.exception.ForbiddenException;
import com.trimit.app.exception.ResourceNotFoundException;
import com.trimit.app.repository.ClickEventRepository;
import com.trimit.app.repository.ShortUrlRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AnalyticsServiceTest {

    @Mock ShortUrlRepository urlRepository;
    @Mock ClickEventRepository clickEventRepository;

    @InjectMocks AnalyticsService analyticsService;

    private User owner;
    private ShortUrl url;
    private final UUID urlId = UUID.randomUUID();
    private final String ownerId = UUID.randomUUID().toString();

    @BeforeEach
    void setUp() {
        owner = new User();
        owner.setId(UUID.fromString(ownerId));

        url = new ShortUrl();
        url.setId(urlId);
        url.setUser(owner);
        url.setShortCode("abc1234");
        url.setOriginalUrl("https://example.com");
        url.setTotalClicks(42L);
    }

    @Test
    void getForUrl_returns_analytics_for_owner() {
        when(urlRepository.findById(urlId)).thenReturn(Optional.of(url));
        when(clickEventRepository.countByUrlIdAndClickedAtAfter(eq(urlId), any(Instant.class))).thenReturn(5L);
        when(clickEventRepository.countByBrowserForUrl(eq(urlId), any(Pageable.class))).thenReturn(List.of());
        when(clickEventRepository.countByDeviceTypeForUrl(eq(urlId), any(Pageable.class))).thenReturn(List.of());
        when(clickEventRepository.countByOsForUrl(eq(urlId), any(Pageable.class))).thenReturn(List.of());
        when(clickEventRepository.getDailyClicksForUrl(eq(urlId), any(Instant.class))).thenReturn(List.of());
        when(clickEventRepository.getClicksByDayOfWeek(urlId)).thenReturn(List.of());

        var result = analyticsService.getForUrl(urlId, ownerId);

        assertThat(result.urlId()).isEqualTo(urlId);
        assertThat(result.totalClicks()).isEqualTo(42L);
    }

    @Test
    void getForUrl_throws_forbidden_for_non_owner() {
        when(urlRepository.findById(urlId)).thenReturn(Optional.of(url));

        String otherId = UUID.randomUUID().toString();
        assertThatThrownBy(() -> analyticsService.getForUrl(urlId, otherId))
            .isInstanceOf(ForbiddenException.class);
    }

    @Test
    void getForUrl_throws_when_url_not_found() {
        when(urlRepository.findById(urlId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> analyticsService.getForUrl(urlId, ownerId))
            .isInstanceOf(ResourceNotFoundException.class);
    }
}
