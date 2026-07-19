package com.trimit.app.service;

import com.trimit.app.entity.ClickEvent;
import com.trimit.app.entity.ShortUrl;
import com.trimit.app.entity.UrlStatus;
import com.trimit.app.exception.BadRequestException;
import com.trimit.app.repository.ClickEventRepository;
import com.trimit.app.repository.ShortUrlRepository;
import com.trimit.app.util.RequestContext;
import com.trimit.app.util.UserAgentParser;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class RedirectService {

    private final UrlService urlService;
    private final ShortUrlRepository urlRepository;
    private final ClickEventRepository clickEventRepository;
    private final UserAgentParser uaParser;
    private final RequestContext requestContext;

    public RedirectService(
        UrlService urlService,
        ShortUrlRepository urlRepository,
        ClickEventRepository clickEventRepository,
        UserAgentParser uaParser,
        RequestContext requestContext
    ) {
        this.urlService = urlService;
        this.urlRepository = urlRepository;
        this.clickEventRepository = clickEventRepository;
        this.uaParser = uaParser;
        this.requestContext = requestContext;
    }

    public String resolveDestination(String shortCode, HttpServletRequest request) {
        ShortUrl url = urlService.findByShortCode(shortCode);

        if (url.isExpired() || url.getStatus() == UrlStatus.EXPIRED) {
            throw new BadRequestException("expired");
        }

        if (url.getStatus() == UrlStatus.DISABLED) {
            throw new BadRequestException("disabled");
        }

        recordClickAsync(url, request);
        return url.getOriginalUrl();
    }

    @Async
    @Transactional
    public void recordClickAsync(ShortUrl url, HttpServletRequest request) {
        String userAgent = request.getHeader("User-Agent");
        String referer = request.getHeader("Referer");
        String ip = requestContext.extractIp(request);

        var event = new ClickEvent();
        event.setUrl(url);
        event.setClickedAt(Instant.now());
        event.setIpAddress(ip);
        event.setUserAgent(userAgent);
        event.setReferer(referer);
        event.setBrowser(uaParser.extractBrowser(userAgent));
        event.setOs(uaParser.extractOs(userAgent));
        event.setDeviceType(uaParser.extractDeviceType(userAgent));
        clickEventRepository.save(event);

        urlRepository.findById(url.getId()).ifPresent(u -> {
            u.setTotalClicks(u.getTotalClicks() + 1);
            u.setLastAccessedAt(Instant.now());
            urlRepository.save(u);
        });
    }
}
