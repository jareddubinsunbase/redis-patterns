package com.dubin.sample.application.lock;

import com.dubin.sample.domain.lock.LockAcquisitionException;
import com.dubin.sample.domain.lock.LockHandle;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.function.Supplier;

/**
 * Default lock orchestration — retry loop with timeout, guaranteed release in {@code finally}.
 */
public class DistributedLockService {

    private static final Logger log = LoggerFactory.getLogger(DistributedLockService.class);
    private static final long POLL_INTERVAL_MS = 50;

    private final DistributedLockPort lockPort;

    public DistributedLockService(DistributedLockPort lockPort) {
        this.lockPort = lockPort;
    }

    public <T> T executeWithLock(String lockKey, Duration waitTimeout, Duration lockTtl, Supplier<T> action) {
        LockHandle handle = acquireWithRetry(lockKey, waitTimeout, lockTtl);
        try {
            return action.get();
        } finally {
            lockPort.release(handle);
        }
    }

    private LockHandle acquireWithRetry(String lockKey, Duration waitTimeout, Duration lockTtl) {
        long deadline = System.nanoTime() + waitTimeout.toNanos();
        while (System.nanoTime() < deadline) {
            try {
                return lockPort.acquire(lockKey, Duration.ZERO, lockTtl);
            } catch (LockAcquisitionException ignored) {
                sleep(POLL_INTERVAL_MS);
            }
        }
        throw new LockAcquisitionException(lockKey);
    }

    private void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new LockAcquisitionException("interrupted");
        }
    }
}
