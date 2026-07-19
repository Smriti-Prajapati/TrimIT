package com.trimit.app.repository;

import com.trimit.app.entity.ClickEvent;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface ClickEventRepository extends JpaRepository<ClickEvent, UUID> {

    long countByUrlId(UUID urlId);

    @Query("SELECT COUNT(c) FROM ClickEvent c WHERE c.url.id = :urlId AND c.clickedAt >= :since")
    long countByUrlIdAndClickedAtAfter(@Param("urlId") UUID urlId, @Param("since") Instant since);

    @Query("SELECT COUNT(c) FROM ClickEvent c WHERE c.url.user.id = :userId AND c.clickedAt >= :since")
    long countByUserIdAndClickedAtAfter(@Param("userId") UUID userId, @Param("since") Instant since);

    @Query("SELECT c.browser, COUNT(c) as cnt FROM ClickEvent c WHERE c.url.id = :urlId GROUP BY c.browser ORDER BY cnt DESC")
    List<Object[]> countByBrowserForUrl(@Param("urlId") UUID urlId, Pageable pageable);

    @Query("SELECT c.os, COUNT(c) as cnt FROM ClickEvent c WHERE c.url.id = :urlId GROUP BY c.os ORDER BY cnt DESC")
    List<Object[]> countByOsForUrl(@Param("urlId") UUID urlId, Pageable pageable);

    @Query("SELECT c.deviceType, COUNT(c) as cnt FROM ClickEvent c WHERE c.url.id = :urlId GROUP BY c.deviceType ORDER BY cnt DESC")
    List<Object[]> countByDeviceTypeForUrl(@Param("urlId") UUID urlId, Pageable pageable);

    @Query(value = """
        SELECT DATE_TRUNC('day', clicked_at) AS day, COUNT(*) AS cnt
        FROM click_events
        WHERE url_id = :urlId AND clicked_at >= :since
        GROUP BY day
        ORDER BY day
        """, nativeQuery = true)
    List<Object[]> getDailyClicksForUrl(@Param("urlId") UUID urlId, @Param("since") Instant since);

    @Query(value = """
        SELECT EXTRACT(DOW FROM clicked_at) AS dow, COUNT(*) AS cnt
        FROM click_events
        WHERE url_id = :urlId
        GROUP BY dow
        ORDER BY dow
        """, nativeQuery = true)
    List<Object[]> getClicksByDayOfWeek(@Param("urlId") UUID urlId);

    @Query("SELECT COUNT(c) FROM ClickEvent c WHERE c.clickedAt >= :since")
    long countByClickedAtAfter(@Param("since") Instant since);

    @Query(value = """
        SELECT DATE_TRUNC('day', clicked_at) AS day, COUNT(*) AS cnt
        FROM click_events
        WHERE clicked_at >= :since
        GROUP BY day
        ORDER BY day
        """, nativeQuery = true)
    List<Object[]> getPlatformDailyClicks(@Param("since") Instant since);
}
