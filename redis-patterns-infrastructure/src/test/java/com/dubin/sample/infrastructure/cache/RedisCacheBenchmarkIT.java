package com.dubin.sample.infrastructure.cache;

import com.dubin.sample.infrastructure.RedisPatternsTestApplication;
import com.dubin.sample.infrastructure.config.RedisPatternsConfiguration;
import org.junit.jupiter.api.Tag;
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

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Lightweight throughput benchmark — run with {@code mvn test -Dgroups=benchmark}.
 *
 * <p>Results are logged and documented in {@code docs/performance.md}.
 */
@SpringBootTest(classes = RedisPatternsTestApplication.class)
@Import(RedisPatternsConfiguration.class)
@Testcontainers
@Tag("benchmark")
class RedisCacheBenchmarkIT {

    private static final int OPERATIONS = 2_000;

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
    void benchmarkCachePutGet() {
        long start = System.nanoTime();
        for (int i = 0; i < OPERATIONS; i++) {
            String key = "bench:" + i;
            cache.put(key, "value-" + i, Duration.ofMinutes(5));
            Optional<String> value = cache.get(key, String.class);
            assertTrue(value.isPresent());
        }
        double elapsedMs = (System.nanoTime() - start) / 1_000_000.0;
        double opsPerSec = (OPERATIONS * 2.0) / (elapsedMs / 1000.0);
        System.out.printf("BENCHMARK cache put+get: %d ops in %.0f ms (%.0f ops/sec)%n",
                OPERATIONS * 2, elapsedMs, opsPerSec);
        // Sanity floor — environment-dependent; catches catastrophic regression
        assertTrue(opsPerSec > 500, "Throughput below regression threshold: " + opsPerSec);
    }
}
