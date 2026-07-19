package com.trimit.app.controller;

import com.trimit.app.dto.response.UrlAnalyticsResponse;
import com.trimit.app.security.AuthenticatedUser;
import com.trimit.app.service.AnalyticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/analytics")
@Tag(name = "Analytics")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/urls/{urlId}")
    @Operation(summary = "Get analytics for a specific URL")
    public ResponseEntity<UrlAnalyticsResponse> getUrlAnalytics(
        @PathVariable UUID urlId,
        @AuthenticatedUser String userId
    ) {
        return ResponseEntity.ok(analyticsService.getForUrl(urlId, userId));
    }
}
