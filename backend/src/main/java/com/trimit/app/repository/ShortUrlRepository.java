package com.trimit.app.repository;

import com.trimit.app.entity.ShortUrl;
import com.trimit.app.entity.UrlStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ShortUrlRepository extends JpaRepository<ShortUrl, UUID> {

    Optional<ShortUrl> findByShortCode(String shortCode);

    boolean existsByShortCode(String shortCode);

    boolean existsByCustomAlias(String customAlias);

    Page<ShortUrl> findByUserId(UUID userId, Pageable pageable);

    @Query("""
        SELECT s FROM ShortUrl s
        WHERE s.user.id = :userId
        AND (:query IS NULL OR LOWER(s.originalUrl) LIKE LOWER(CONCAT('%', :query, '%'))
             OR LOWER(s.shortCode) LIKE LOWER(CONCAT('%', :query, '%'))
             OR LOWER(COALESCE(s.customAlias, '')) LIKE LOWER(CONCAT('%', :query, '%')))
        AND (:status IS NULL OR s.status = :status)
        """)
    Page<ShortUrl> searchByUser(
        @Param("userId") UUID userId,
        @Param("query") String query,
        @Param("status") UrlStatus status,
        Pageable pageable
    );

    @Query("SELECT s FROM ShortUrl s WHERE s.status = 'ACTIVE' AND s.expiresAt IS NOT NULL AND s.expiresAt < :now")
    List<ShortUrl> findExpiredUrls(@Param("now") Instant now);

    @Modifying
    @Query("UPDATE ShortUrl s SET s.status = 'EXPIRED' WHERE s.status = 'ACTIVE' AND s.expiresAt IS NOT NULL AND s.expiresAt < :now")
    int markExpiredUrls(@Param("now") Instant now);

    @Query("SELECT COUNT(s) FROM ShortUrl s WHERE s.user.id = :userId AND s.status = :status")
    long countByUserIdAndStatus(@Param("userId") UUID userId, @Param("status") UrlStatus status);

    @Query("SELECT COUNT(s) FROM ShortUrl s WHERE s.user.id = :userId")
    long countByUserId(@Param("userId") UUID userId);

    @Query("SELECT s FROM ShortUrl s WHERE s.user.id = :userId ORDER BY s.totalClicks DESC")
    List<ShortUrl> findTopByUserIdOrderByClicksDesc(@Param("userId") UUID userId, Pageable pageable);

    @Query("SELECT s FROM ShortUrl s ORDER BY s.totalClicks DESC")
    Page<ShortUrl> findTopLinksByClicks(Pageable pageable);

    @Query("SELECT COUNT(s) FROM ShortUrl s WHERE s.createdAt >= :since")
    long countByCreatedAtAfter(@Param("since") Instant since);

    @Query("SELECT SUM(s.totalClicks) FROM ShortUrl s")
    Long sumTotalClicks();

    @Query("SELECT SUM(s.totalClicks) FROM ShortUrl s WHERE s.user.id = :userId")
    Long sumClicksByUserId(@Param("userId") UUID userId);
}
