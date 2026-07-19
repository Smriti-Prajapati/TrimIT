package com.trimit.app.dto.response;

import java.util.List;

public record UserDashboardResponse(
    long totalUrls,
    long activeUrls,
    long expiredUrls,
    long disabledUrls,
    long totalClicks,
    long todayClicks,
    long weekClicks,
    UrlResponse mostClickedLink,
    List<UrlResponse> recentUrls
) {}
