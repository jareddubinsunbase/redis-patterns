package com.dubin.sample.domain.ratelimit;

/** Identifies which rate limiting algorithm was applied. */
public enum RateLimitAlgorithm {
    TOKEN_BUCKET,
    SLIDING_WINDOW
}
