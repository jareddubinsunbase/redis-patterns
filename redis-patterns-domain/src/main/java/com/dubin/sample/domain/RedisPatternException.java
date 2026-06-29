package com.dubin.sample.domain;

/**
 * Base exception for Redis pattern failures.
 *
 * <p><strong>Why:</strong> Allows callers to distinguish infrastructure failures from
 * business outcomes like {@link com.dubin.sample.domain.lock.LockAcquisitionException}.
 */
public abstract class RedisPatternException extends RuntimeException {

    private final String code;

    protected RedisPatternException(String code, String message) {
        super(message);
        this.code = code;
    }

    protected RedisPatternException(String code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
