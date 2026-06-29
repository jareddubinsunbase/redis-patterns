package com.dubin.sample.domain.lock;

import java.time.Instant;
import java.util.Objects;

/**
 * Handle returned when a distributed lock is successfully acquired.
 *
 * <p><strong>Why:</strong> Carries the owner token required for safe release (compare-and-delete).
 */
public final class LockHandle {

    private final String lockKey;
    private final String ownerToken;
    private final Instant acquiredAt;
    private final long ttlSeconds;

    public LockHandle(String lockKey, String ownerToken, Instant acquiredAt, long ttlSeconds) {
        this.lockKey = Objects.requireNonNull(lockKey);
        this.ownerToken = Objects.requireNonNull(ownerToken);
        this.acquiredAt = Objects.requireNonNull(acquiredAt);
        this.ttlSeconds = ttlSeconds;
    }

    public String getLockKey() {
        return lockKey;
    }

    public String getOwnerToken() {
        return ownerToken;
    }

    public Instant getAcquiredAt() {
        return acquiredAt;
    }

    public long getTtlSeconds() {
        return ttlSeconds;
    }
}
