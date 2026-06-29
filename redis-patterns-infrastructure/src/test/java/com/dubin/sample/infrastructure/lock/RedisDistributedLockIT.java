package com.dubin.sample.infrastructure.lock;

import com.dubin.sample.application.lock.DistributedLockPort;
import com.dubin.sample.domain.lock.LockAcquisitionException;
import com.dubin.sample.domain.lock.LockHandle;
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
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest(classes = RedisPatternsTestApplication.class)
@Import(RedisPatternsConfiguration.class)
@Testcontainers
class RedisDistributedLockIT {

    @Container
    static GenericContainer<?> redis = new GenericContainer<>(DockerImageName.parse("redis:7-alpine"))
            .withExposedPorts(6379);

    @DynamicPropertySource
    static void redisProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.data.redis.host", redis::getHost);
        registry.add("spring.data.redis.port", () -> redis.getMappedPort(6379));
    }

    @Autowired
    private DistributedLockPort lockPort;

    @Test
    void shouldAcquireAndReleaseLock() {
        LockHandle handle = lockPort.acquire("job-1", Duration.ZERO, Duration.ofSeconds(5));
        lockPort.release(handle);
    }

    @Test
    void shouldRejectSecondLock_whileHeld() {
        LockHandle first = lockPort.acquire("job-2", Duration.ZERO, Duration.ofSeconds(5));
        assertThrows(LockAcquisitionException.class,
                () -> lockPort.acquire("job-2", Duration.ZERO, Duration.ofSeconds(5)));
        lockPort.release(first);
    }

    @Test
    void shouldExecuteSerially_withExecuteWithLock() {
        AtomicInteger counter = new AtomicInteger();
        lockPort.executeWithLock("counter", Duration.ZERO, Duration.ofSeconds(5), () -> {
            counter.incrementAndGet();
            return null;
        });
        assertEquals(1, counter.get());
    }
}
