package com.trimit.app.service;

import com.trimit.app.entity.ShortUrl;
import com.trimit.app.entity.UrlStatus;
import com.trimit.app.exception.BadRequestException;
import com.trimit.app.repository.ClickEventRepository;
import com.trimit.app.repository.ShortUrlRepository;
import com.trimit.app.util.RequestContext;
import com.trimit.app.util.UserAgentParser;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RedirectServiceTest {

    @Mock UrlService urlService;
    @Mock ShortUrlRepository urlRepository;
    @Mock ClickEventRepository clickEventRepository;
    @Mock UserAgentParser uaParser;
    @Mock RequestContext requestContext;

    @InjectMocks RedirectService redirectService;

    private ShortUrl activeUrl;
    private HttpServletRequest httpRequest;

    @BeforeEach
    void setUp() {
        activeUrl = new ShortUrl();
        activeUrl.setId(UUID.randomUUID());
        activeUrl.setShortCode("abc1234");
        activeUrl.setOriginalUrl("https://example.com");
        activeUrl.setStatus(UrlStatus.ACTIVE);

        httpRequest = mock(HttpServletRequest.class);
    }

    @Test
    void resolveDestination_returns_original_url_for_active_link() {
        when(urlService.findByShortCode("abc1234")).thenReturn(activeUrl);

        String dest = redirectService.resolveDestination("abc1234", httpRequest);

        assertThat(dest).isEqualTo("https://example.com");
    }

    @Test
    void resolveDestination_throws_for_expired_url() {
        activeUrl.setExpiresAt(Instant.now().minus(1, ChronoUnit.HOURS));
        when(urlService.findByShortCode("abc1234")).thenReturn(activeUrl);

        assertThatThrownBy(() -> redirectService.resolveDestination("abc1234", httpRequest))
            .isInstanceOf(BadRequestException.class)
            .hasMessage("expired");
    }

    @Test
    void resolveDestination_throws_for_disabled_url() {
        activeUrl.setStatus(UrlStatus.DISABLED);
        when(urlService.findByShortCode("abc1234")).thenReturn(activeUrl);

        assertThatThrownBy(() -> redirectService.resolveDestination("abc1234", httpRequest))
            .isInstanceOf(BadRequestException.class)
            .hasMessage("disabled");
    }
}
