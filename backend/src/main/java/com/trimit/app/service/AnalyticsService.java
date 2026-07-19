package com.trimit.app.service;

import com.trimit.app.dto.response.UrlAnalyticsResponse;
import com.trimit.app.exception.ForbiddenException;
import com.trimit.app.exception.ResourceNotFoundException;
import com.trimit.app.repository.ClickEventRepository;
import com.trimit.app.repository.ShortUrlRepository;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class AnalyticsService {

    private final ShortUrlRepository urlRepository;
    private final ClickEventRepository clickEventRepository;

    public AnalyticsService(ShortUrlRepository urlRepository, ClickEventRepository clickEventRepository) {
        this.urlRepository = urlRepository;
        this.clickEventRepository = clickEventRepository;
    }

    @Cacheable(value = "analytics", key = "#urlId")
    public UrlAnalyticsResponse getForUrl(UUID urlId, String requestingUserId) {
        var url = urlRepository.findById(urlId)
            .orElseThrow(() -> ResourceNotFoundException.forUrl(urlId.toString()));

        if (!url.getUser().getId().toString().equals(requestingUserId)) {
            throw new ForbiddenException("Access denied");
        }

        Instant now = Instant.now();
        Instant startOfDay = now.truncatedTo(ChronoUnit.DAYS);
        Instant weekAgo = now.minus(7, ChronoUnit.DAYS);
        Instant monthAgo = now.minus(30, ChronoUnit.DAYS);
        Instant thirtyDaysAgo = now.minus(30, ChronoUnit.DAYS);

        long today = clickEventRepository.countByUrlIdAndClickedAtAfter(urlId, startOfDay);
        long week = clickEventRepository.countByUrlIdAndClickedAtAfter(urlId, weekAgo);
        long month = clickEventRepository.countByUrlIdAndClickedAtAfter(urlId, monthAgo);

        var topLimit = PageRequest.of(0, 5);

        List<Map<String, Object>> browsers = clickEventRepository.countByBrowserForUrl(urlId, topLimit)
            .stream().map(row -> Map.<String, Object>of("name", nullToUnknown(row[0]), "count", row[1])).toList();

        List<Map<String, Object>> devices = clickEventRepository.countByDeviceTypeForUrl(urlId, topLimit)
            .stream().map(row -> Map.<String, Object>of("name", nullToUnknown(row[0]), "count", row[1])).toList();

        List<Map<String, Object>> os = clickEventRepository.countByOsForUrl(urlId, topLimit)
            .stream().map(row -> Map.<String, Object>of("name", nullToUnknown(row[0]), "count", row[1])).toList();

        List<Map<String, Object>> daily = clickEventRepository.getDailyClicksForUrl(urlId, thirtyDaysAgo)
            .stream().map(row -> Map.<String, Object>of("date", row[0].toString(), "count", row[1])).toList();

        List<Map<String, Object>> byDow = clickEventRepository.getClicksByDayOfWeek(urlId)
            .stream().map(row -> {
                int dow = ((Number) row[0]).intValue();
                String[] days = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
                return Map.<String, Object>of("day", days[dow % 7], "count", row[1]);
            }).toList();

        return new UrlAnalyticsResponse(
            urlId,
            url.getShortCode(),
            url.getOriginalUrl(),
            url.getTotalClicks(),
            today,
            week,
            month,
            url.getLastAccessedAt(),
            browsers,
            devices,
            os,
            daily,
            byDow
        );
    }

    private String nullToUnknown(Object val) {
        return val != null ? val.toString() : "Unknown";
    }
}
