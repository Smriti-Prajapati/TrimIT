package com.trimit.app.repository;

import com.trimit.app.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByEmail(String email);

    Optional<User> findByUsername(String username);

    boolean existsByEmail(String email);

    boolean existsByUsername(String username);

    @Query("SELECT u FROM User u ORDER BY u.createdAt DESC")
    Page<User> findAllOrderByCreatedAtDesc(Pageable pageable);

    @Query("SELECT COUNT(u) FROM User u WHERE u.createdAt >= :since")
    long countByCreatedAtAfter(Instant since);

    @Query("SELECT u.id, u.username, u.email, COUNT(url.id) as urlCount FROM User u LEFT JOIN u.urls url GROUP BY u.id, u.username, u.email ORDER BY urlCount DESC")
    Page<Object[]> findTopUsersByUrlCount(Pageable pageable);
}
