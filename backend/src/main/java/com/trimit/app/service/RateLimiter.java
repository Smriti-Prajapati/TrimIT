package com.trimit.app.service;

import com.trimit.app.exception.RateLimitExceededException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class RateLimiter {

    private final RedisTemplate<String, Object> redis;
    private final int urlCreationLimit;
    private final int loginLimit;

    public RateLimiter(
        RedisTemplate<String, Object> redis,
        @Value("${trimit.rate-limit.url-creation-per-hour}") int urlCreationLimit,
        @Value("${trimit.rate-limit.login-attempts-per-minute}") int loginLimit
    ) {
        this.redis = redis;
        this.urlCreationLimit = urlCreationLimit;
        this.loginLimit = loginLimit;
    }

    public void checkUrlCreation(String userId) {
        String key = "rl:url:" + userId;
        Long count = redis.opsForValue().increment(key);
        if (count == 1) {
            redis.expire(key, Duration.ofHours(1));
        }
        if (count > urlCreationLimit) {
            throw new RateLimitExceededException("URL creation limit exceeded. Try again in an hour.");
        }
    }

    public void checkLogin(String ip) {
        String key = "rl:login:" + ip;
        Long count = redis.opsForValue().increment(key);
        if (count == 1) {
            redis.expire(key, Duration.ofMinutes(1));
        }
        if (count > loginLimit) {
            throw new RateLimitExceededException("Too many login attempts. Please wait a minute.");
        }
    }
}
