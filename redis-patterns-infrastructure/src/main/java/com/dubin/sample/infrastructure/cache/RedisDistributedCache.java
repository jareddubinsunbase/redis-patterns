package com.dubin.sample.infrastructure.cache;

import com.dubin.sample.application.cache.DistributedCachePort;
import com.dubin.sample.infrastructure.support.RedisSupport;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.time.Duration;
import java.util.Optional;
import java.util.Set;

/**
 * Redis-backed distributed cache with TTL and prefix-based invalidation.
 *
 * <p><strong>Why:</strong> JSON serialization keeps values human-readable in redis-cli;
 * namespace prefix avoids key collisions with locks/rate-limit keys.
 */
public class RedisDistributedCache implements DistributedCachePort {

    private static final Logger log = LoggerFactory.getLogger(RedisDistributedCache.class);
    private static final String NAMESPACE_SEPARATOR = ":";

    private final StringRedisTemplate redis;
    private final ObjectMapper objectMapper;
    private final String defaultNamespace;

    public RedisDistributedCache(StringRedisTemplate redis, ObjectMapper objectMapper, String defaultNamespace) {
        this.redis = redis;
        this.objectMapper = objectMapper;
        this.defaultNamespace = defaultNamespace;
    }

    @Override
    public <T> Optional<T> get(String key, Class<T> type) {
        return RedisSupport.execute(() -> {
            String json = redis.opsForValue().get(namespaced(key));
            if (json == null) {
                log.debug("Cache miss key={}", key);
                return Optional.empty();
            }
            try {
                log.debug("Cache hit key={}", key);
                return Optional.of(objectMapper.readValue(json, type));
            } catch (JsonProcessingException e) {
                log.warn("Invalid cache payload key={}", key, e);
                evict(key);
                return Optional.empty();
            }
        });
    }

    @Override
    public <T> void put(String key, T value, Duration ttl) {
        RedisSupport.execute(() -> {
            try {
                redis.opsForValue().set(namespaced(key), objectMapper.writeValueAsString(value), ttl);
                log.debug("Cached key={} ttl={}", key, ttl);
            } catch (JsonProcessingException e) {
                throw new IllegalArgumentException("Cannot serialize cache value for key: " + key, e);
            }
            return null;
        });
    }

    @Override
    public void evict(String key) {
        RedisSupport.execute(() -> {
            redis.delete(namespaced(key));
            return null;
        });
    }

    @Override
    public void evictByPrefix(String keyPrefix) {
        RedisSupport.execute(() -> {
            String pattern = namespaced(keyPrefix) + "*";
            Set<String> keys = redis.keys(pattern);
            if (keys != null && !keys.isEmpty()) {
                redis.delete(keys);
                log.info("Evicted {} keys matching prefix={}", keys.size(), keyPrefix);
            }
            return null;
        });
    }

    @Override
    public void clearNamespace(String namespace) {
        evictByPrefix(namespace + NAMESPACE_SEPARATOR);
    }

    private String namespaced(String key) {
        return defaultNamespace + NAMESPACE_SEPARATOR + key;
    }
}
