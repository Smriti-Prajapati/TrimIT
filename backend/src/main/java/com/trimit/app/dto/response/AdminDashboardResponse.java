package com.trimit.app.dto.response;

import java.util.List;
import java.util.Map;

public record AdminDashboardResponse(
    long totalUsers,
    long totalUrls,
    long totalRedirects,
    long newUsersThisWeek,
    long newUrlsThisWeek,
    long redirectsThisWeek,
    List<Map<String, Object>> topUsers,
    List<UrlResponse> topLinks,
    List<UserResponse> recentRegistrations,
    List<Map<String, Object>> platformGrowth
) {}
