package com.dubin.sample.infrastructure.lock;

import com.dubin.sample.application.lock.DistributedLockPort;
import com.dubin.sample.domain.lock.LockAcquisitionException;
import com.dubin.sample.domain.lock.LockHandle;
import com.dubin.sample.infrastructure.support.RedisSupport;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;

/**
 * Redis distributed lock using {@code SET key token NX EX ttl}.
 *
 * <p><strong>Why:</strong> Owner token + Lua release prevents a slow node from deleting a lock
 * re-acquired by another instance after TTL expiry.
 */
public class RedisDistributedLock implements DistributedLockPort {

    private static final Logger log = LoggerFactory.getLogger(RedisDistributedLock.class);
    private static final String LOCK_PREFIX = "lock:";

    private final StringRedisTemplate redis;
    private final DefaultRedisScript<Long> releaseScript;

    public RedisDistributedLock(StringRedisTemplate redis, DefaultRedisScript<Long> releaseScript) {
        this.redis = redis;
        this.releaseScript = releaseScript;
    }

    @Override
    public LockHandle acquire(String lockKey, Duration waitTimeout, Duration lockTtl) {
        String token = UUID.randomUUID().toString();
        String redisKey = LOCK_PREFIX + lockKey;
        Boolean acquired = RedisSupport.execute(() ->
                redis.opsForValue().setIfAbsent(redisKey, token, lockTtl));
        if (Boolean.TRUE.equals(acquired)) {
            log.debug("Lock acquired key={}", lockKey);
            return new LockHandle(lockKey, token, Instant.now(), lockTtl.toSeconds());
        }
        throw new LockAcquisitionException(lockKey);
    }

    @Override
    public void release(LockHandle handle) {
        RedisSupport.execute(() -> {
            Long result = redis.execute(releaseScript, List.of(LOCK_PREFIX + handle.getLockKey()), handle.getOwnerToken());
            log.debug("Lock released key={} deleted={}", handle.getLockKey(), result);
            return null;
        });
    }

    @Override
    public <T> T executeWithLock(String lockKey, Duration waitTimeout, Duration lockTtl, Supplier<T> action) {
        LockHandle handle = acquire(lockKey, waitTimeout, lockTtl);
        try {
            return action.get();
        } finally {
            release(handle);
        }
    }
}
