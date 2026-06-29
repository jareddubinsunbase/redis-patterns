package com.dubin.sample.application.ratelimit;

import com.dubin.sample.domain.ratelimit.RateLimitAlgorithm;
import com.dubin.sample.domain.ratelimit.RateLimitResult;

/**
 * Rate limiting facade supporting multiple algorithms behind one port.
 */
public interface RateLimiterPort {

    RateLimitResult check(String key, RateLimitAlgorithm algorithm, int limit, int windowSeconds);
}
