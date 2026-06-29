package com.dubin.sample.infrastructure.ratelimit;

import com.dubin.sample.application.ratelimit.RateLimiterPort;
import com.dubin.sample.domain.ratelimit.RateLimitAlgorithm;
import com.dubin.sample.domain.ratelimit.RateLimitResult;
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

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(classes = RedisPatternsTestApplication.class)
@Import(RedisPatternsConfiguration.class)
@Testcontainers
class RedisRateLimiterIT {

    @Container
    static GenericContainer<?> redis = new GenericContainer<>(DockerImageName.parse("redis:7-alpine"))
            .withExposedPorts(6379);

    @DynamicPropertySource
    static void redisProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.data.redis.host", redis::getHost);
        registry.add("spring.data.redis.port", () -> redis.getMappedPort(6379));
    }

    @Autowired
    private RateLimiterPort rateLimiter;

    @Test
    void shouldAllowRequests_withinTokenBucketLimit() {
        String key = "tb-" + System.nanoTime();
        for (int i = 0; i < 5; i++) {
            RateLimitResult result = rateLimiter.check(key, RateLimitAlgorithm.TOKEN_BUCKET, 5, 60);
            assertTrue(result.allowed(), "request " + i);
        }
        RateLimitResult denied = rateLimiter.check(key, RateLimitAlgorithm.TOKEN_BUCKET, 5, 60);
        assertFalse(denied.allowed());
    }

    @Test
    void shouldAllowRequests_withinSlidingWindowLimit() {
        String key = "sw-" + System.nanoTime();
        for (int i = 0; i < 3; i++) {
            RateLimitResult result = rateLimiter.check(key, RateLimitAlgorithm.SLIDING_WINDOW, 3, 60);
            assertTrue(result.allowed());
        }
        assertFalse(rateLimiter.check(key, RateLimitAlgorithm.SLIDING_WINDOW, 3, 60).allowed());
    }
}
