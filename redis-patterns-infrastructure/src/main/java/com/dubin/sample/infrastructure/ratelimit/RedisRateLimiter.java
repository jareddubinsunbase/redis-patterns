package com.dubin.sample.infrastructure.ratelimit;

import com.dubin.sample.application.ratelimit.RateLimiterPort;
import com.dubin.sample.domain.ratelimit.RateLimitAlgorithm;
import com.dubin.sample.domain.ratelimit.RateLimitResult;
import com.dubin.sample.infrastructure.support.RedisSupport;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;

import java.util.List;
import java.util.UUID;

/**
 * Redis rate limiter supporting token bucket and sliding window algorithms via Lua.
 *
 * <p><strong>Why:</strong> Lua scripts execute atomically on the server — critical for correct
 * counts under concurrent requests from many application nodes.
 */
public class RedisRateLimiter implements RateLimiterPort {

    private static final String RATE_PREFIX = "rate:";

    private final StringRedisTemplate redis;
    private final DefaultRedisScript<List<Long>> tokenBucketScript;
    private final DefaultRedisScript<List<Long>> slidingWindowScript;

    public RedisRateLimiter(StringRedisTemplate redis,
                            DefaultRedisScript<List<Long>> tokenBucketScript,
                            DefaultRedisScript<List<Long>> slidingWindowScript) {
        this.redis = redis;
        this.tokenBucketScript = tokenBucketScript;
        this.slidingWindowScript = slidingWindowScript;
    }

    @Override
    public RateLimitResult check(String key, RateLimitAlgorithm algorithm, int limit, int windowSeconds) {
        return RedisSupport.execute(() -> switch (algorithm) {
            case TOKEN_BUCKET -> tokenBucket(key, limit, windowSeconds);
            case SLIDING_WINDOW -> slidingWindow(key, limit, windowSeconds);
        });
    }

    private RateLimitResult tokenBucket(String key, int capacity, int windowSeconds) {
        // Refill rate: capacity tokens per window (smooth refill over the window)
        double refillPerSecond = (double) capacity / windowSeconds;
        long nowMs = System.currentTimeMillis();
        List<Long> result = redis.execute(tokenBucketScript,
                List.of(RATE_PREFIX + "tb:" + key),
                String.valueOf(capacity),
                String.valueOf(refillPerSecond),
                String.valueOf(nowMs),
                String.valueOf(windowSeconds * 2L));
        return toResult(result);
    }

    private RateLimitResult slidingWindow(String key, int limit, int windowSeconds) {
        long nowMs = System.currentTimeMillis();
        String member = nowMs + "-" + UUID.randomUUID();
        List<Long> result = redis.execute(slidingWindowScript,
                List.of(RATE_PREFIX + "sw:" + key),
                String.valueOf(nowMs),
                String.valueOf(windowSeconds),
                String.valueOf(limit),
                member);
        return toResult(result);
    }

    private RateLimitResult toResult(List<Long> result) {
        if (result == null || result.size() < 2) {
            return RateLimitResult.denied(1000);
        }
        boolean allowed = result.get(0) == 1L;
        long second = result.get(1);
        return allowed ? RateLimitResult.allowed(second) : RateLimitResult.denied(second);
    }
}
