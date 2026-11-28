package org.qalambit.gallery.ratelimit;

import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class RateLimiter {
    private final StringRedisTemplate redis;

    public boolean allow(String key, int limit, Duration window) {
        String redisKey = "rl:" + key;
        try{
            // creates the counter with a TTL only if it doesn't exist yet
            redis.opsForValue().setIfAbsent(redisKey, "0", window);
            Long count = redis.opsForValue().increment(redisKey);
            return count != null && count <= limit;
        }catch (DataAccessException e) {
            return true;
        }


    }

}
