package com.dubin.sample.application.lock;

import com.dubin.sample.domain.lock.LockHandle;

import java.time.Duration;
import java.util.function.Supplier;

/**
 * Distributed lock for coordinating work across JVM instances.
 *
 * <p><strong>Why:</strong> Prevents duplicate processing (cron overlap, double-submit) when
 * multiple app nodes run concurrently.
 */
public interface DistributedLockPort {

    LockHandle acquire(String lockKey, Duration waitTimeout, Duration lockTtl);

    void release(LockHandle handle);

    /** Acquires lock, runs action, releases in {@code finally} — preferred API for most callers. */
    <T> T executeWithLock(String lockKey, Duration waitTimeout, Duration lockTtl, Supplier<T> action);
}
