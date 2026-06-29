package com.dubin.sample.domain.lock;

import com.dubin.sample.domain.RedisPatternException;

/** Lock could not be acquired within the configured wait timeout. */
public class LockAcquisitionException extends RedisPatternException {

    public LockAcquisitionException(String lockKey) {
        super("LOCK_NOT_ACQUIRED", "Failed to acquire lock: " + lockKey);
    }
}
