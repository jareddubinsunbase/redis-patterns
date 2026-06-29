package com.dubin.sample.infrastructure.cache;

import com.dubin.sample.infrastructure.RedisPatternsTestApplication;
import com.dubin.sample.infrastructure.config.RedisPatternsConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import java.time.Duration;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(classes = RedisPatternsTestApplication.class)
@Import(RedisPatternsConfiguration.class)
@Testcontainers
class RedisDistributedCacheIT {

    @Container
    static GenericContainer<?> redis = new GenericContainer<>(DockerImageName.parse("redis:7-alpine"))
            .withExposedPorts(6379);

    @DynamicPropertySource
    static void redisProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.data.redis.host", redis::getHost);
        registry.add("spring.data.redis.port", () -> redis.getMappedPort(6379));
    }

    @Autowired
    private RedisDistributedCache cache;

    @Test
    void shouldCacheValue_withTtl() {
        cache.put("item:1", "alpha", Duration.ofSeconds(60));
        Optional<String> value = cache.get("item:1", String.class);
        assertTrue(value.isPresent());
        assertEquals("alpha", value.get());
    }

    @Test
    void shouldEvictByPrefix() {
        cache.put("product:a", "A", Duration.ofMinutes(1));
        cache.put("product:b", "B", Duration.ofMinutes(1));
        cache.evictByPrefix("product:");
        assertTrue(cache.get("product:a", String.class).isEmpty());
    }
}
