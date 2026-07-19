package com.trimit.app.service;

import com.trimit.app.dto.response.AdminDashboardResponse;
import com.trimit.app.dto.response.UrlResponse;
import com.trimit.app.dto.response.UserDashboardResponse;
import com.trimit.app.dto.response.UserResponse;
import com.trimit.app.entity.UrlStatus;
import com.trimit.app.mapper.UrlMapper;
import com.trimit.app.mapper.UserMapper;
import com.trimit.app.repository.ClickEventRepository;
import com.trimit.app.repository.ShortUrlRepository;
import com.trimit.app.repository.UserRepository;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class DashboardService {

    private final ShortUrlRepository urlRepository;
    private final UserRepository userRepository;
    private final ClickEventRepository clickEventRepository;
    private final UrlMapper urlMapper;
    private final UserMapper userMapper;

    public DashboardService(
        ShortUrlRepository urlRepository,
        UserRepository userRepository,
        ClickEventRepository clickEventRepository,
        UrlMapper urlMapper,
        UserMapper userMapper
    ) {
        this.urlRepository = urlRepository;
        this.userRepository = userRepository;
        this.clickEventRepository = clickEventRepository;
        this.urlMapper = urlMapper;
        this.userMapper = userMapper;
    }

    @Cacheable(value = "dashboard", key = "'user:' + #userId")
    public UserDashboardResponse getUserDashboard(String userId) {
        UUID uid = UUID.fromString(userId);
        Instant now = Instant.now();
        Instant startOfDay = now.truncatedTo(ChronoUnit.DAYS);
        Instant weekAgo = now.minus(7, ChronoUnit.DAYS);

        long total = urlRepository.countByUserId(uid);
        long active = urlRepository.countByUserIdAndStatus(uid, UrlStatus.ACTIVE);
        long expired = urlRepository.countByUserIdAndStatus(uid, UrlStatus.EXPIRED);
        long disabled = urlRepository.countByUserIdAndStatus(uid, UrlStatus.DISABLED);
        long todayClicks = clickEventRepository.countByUserIdAndClickedAtAfter(uid, startOfDay);
        long weekClicks = clickEventRepository.countByUserIdAndClickedAtAfter(uid, weekAgo);

        List<UrlResponse> topLinks = urlRepository
            .findTopByUserIdOrderByClicksDesc(uid, PageRequest.of(0, 1))
            .stream().map(urlMapper::toResponse).toList();

        UrlResponse mostClicked = topLinks.isEmpty() ? null : topLinks.get(0);

        Long totalClicksRaw = urlRepository.sumClicksByUserId(uid);
        long totalClicks = totalClicksRaw != null ? totalClicksRaw : 0L;

        List<UrlResponse> recent = urlRepository
            .findByUserId(uid, PageRequest.of(0, 5, Sort.by(Sort.Direction.DESC, "createdAt")))
            .stream().map(urlMapper::toResponse).toList();

        return new UserDashboardResponse(total, active, expired, disabled, totalClicks, todayClicks, weekClicks, mostClicked, recent);
    }

    @Cacheable(value = "adminDashboard")
    public AdminDashboardResponse getAdminDashboard() {
        Instant now = Instant.now();
        Instant weekAgo = now.minus(7, ChronoUnit.DAYS);
        Instant thirtyDaysAgo = now.minus(30, ChronoUnit.DAYS);

        long totalUsers = userRepository.count();
        long totalUrls = urlRepository.count();
        Long totalRedirects = urlRepository.sumTotalClicks();
        long newUsers = userRepository.countByCreatedAtAfter(weekAgo);
        long newUrls = urlRepository.countByCreatedAtAfter(weekAgo);
        long redirectsThisWeek = clickEventRepository.countByClickedAtAfter(weekAgo);

        List<Map<String, Object>> topUsers = userRepository.findTopUsersByUrlCount(PageRequest.of(0, 5))
            .stream().map(row -> Map.<String, Object>of(
                "userId", row[0].toString(),
                "username", row[1],
                "email", row[2],
                "urlCount", row[3]
            )).toList();

        List<UrlResponse> topLinks = urlRepository.findTopLinksByClicks(PageRequest.of(0, 5))
            .stream().map(urlMapper::toResponse).toList();

        List<UserResponse> recentRegistrations = userRepository
            .findAllOrderByCreatedAtDesc(PageRequest.of(0, 5))
            .stream().map(userMapper::toResponse).toList();

        List<Map<String, Object>> growth = clickEventRepository.getPlatformDailyClicks(thirtyDaysAgo)
            .stream().map(row -> Map.<String, Object>of("date", row[0].toString(), "count", row[1])).toList();

        return new AdminDashboardResponse(
            totalUsers, totalUrls,
            totalRedirects != null ? totalRedirects : 0L,
            newUsers, newUrls, redirectsThisWeek,
            topUsers, topLinks, recentRegistrations, growth
        );
    }
}
