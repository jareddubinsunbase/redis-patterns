package com.dubin.sample.application.cache;

import java.time.Duration;
import java.util.Optional;

/**
 * Distributed cache abstraction with TTL and invalidation.
 *
 * <p><strong>Why:</strong> Decouples application code from Redis key naming and serialization.
 */
public interface DistributedCachePort {

    <T> Optional<T> get(String key, Class<T> type);

    <T> void put(String key, T value, Duration ttl);

    void evict(String key);

    /** Removes all keys matching a prefix pattern (e.g. {@code user:123:*}). */
    void evictByPrefix(String keyPrefix);

    void clearNamespace(String namespace);
}
