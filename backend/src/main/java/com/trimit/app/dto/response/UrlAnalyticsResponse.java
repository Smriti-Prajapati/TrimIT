package com.trimit.app.dto.response;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public record UrlAnalyticsResponse(
    UUID urlId,
    String shortCode,
    String originalUrl,
    long totalClicks,
    long todayClicks,
    long weekClicks,
    long monthClicks,
    Instant lastAccessedAt,
    List<Map<String, Object>> browserBreakdown,
    List<Map<String, Object>> deviceBreakdown,
    List<Map<String, Object>> osBreakdown,
    List<Map<String, Object>> dailyClicks,
    List<Map<String, Object>> clicksByDayOfWeek
) {}
