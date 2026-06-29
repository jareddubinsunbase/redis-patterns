package com.dubin.sample.domain;

/** Redis is unreachable or returned an unexpected error. */
public class RedisUnavailableException extends RedisPatternException {

    public RedisUnavailableException(String message, Throwable cause) {
        super("REDIS_UNAVAILABLE", message, cause);
    }
}
