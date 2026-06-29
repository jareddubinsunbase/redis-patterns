package com.dubin.sample.domain.ratelimit;

/**
 * Outcome of a rate limit check.
 *
 * @param allowed       whether the request is permitted
 * @param remaining     tokens/requests remaining in the current window
 * @param retryAfterMs  suggested client backoff when {@code allowed} is false
 */
public record RateLimitResult(boolean allowed, long remaining, long retryAfterMs) {

    public static RateLimitResult allowed(long remaining) {
        return new RateLimitResult(true, remaining, 0);
    }

    public static RateLimitResult denied(long retryAfterMs) {
        return new RateLimitResult(false, 0, retryAfterMs);
    }
}
