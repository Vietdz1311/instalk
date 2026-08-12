package com.instalk.backend.service;

import java.time.Duration;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class PasswordResetRateLimitService {

    private static final String COOLDOWN_PREFIX = "pwd-reset-cooldown:";
    private static final Duration COOLDOWN_DURATION = Duration.ofSeconds(60);

    private final RedisTemplate<String, String> redisTemplate;

    public PasswordResetRateLimitService(RedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    /**
     * Check if the user is currently in the cooldown period.
     * * @return true if still in cooldown (cannot send yet)
     */
    public boolean isInCooldown(String email) {
        String key = COOLDOWN_PREFIX + email;
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }

    /**
     * Get the remaining seconds before the next send.
     */
    public long getRemainingCooldownSeconds(String email) {
        String key = COOLDOWN_PREFIX + email;
        Long ttl = redisTemplate.getExpire(key);
        return ttl != null && ttl > 0 ? ttl : 0;
    }

    /**
     * Mark the user who just sent the email and start the cooldown timer.
     */
    public void markRequestSent(String email) {
        String key = COOLDOWN_PREFIX + email;
        redisTemplate.opsForValue().set(key, "1", COOLDOWN_DURATION);
    }
}