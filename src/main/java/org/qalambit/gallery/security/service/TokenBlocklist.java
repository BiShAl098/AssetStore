package org.qalambit.gallery.security.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class TokenBlocklist {

    private final StringRedisTemplate redis;

    public void block(String jti, Instant expiresAt) {
        if (jti == null || expiresAt == null) return;
        Duration ttl = Duration.between(Instant.now(), expiresAt);
        if (ttl.isNegative() || ttl.isZero()) return;   // already expired, nothing to block
        redis.opsForValue().set("bl:" + jti, "1", ttl);
    }

    public boolean isBlocked(String jti) {
        if (jti == null) return false;
        return Boolean.TRUE.equals(redis.hasKey("bl:" + jti));
    }
}
