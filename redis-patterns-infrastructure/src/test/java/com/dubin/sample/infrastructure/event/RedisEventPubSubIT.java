package com.dubin.sample.infrastructure.event;

import com.dubin.sample.application.event.EventPublisherPort;
import com.dubin.sample.application.event.EventSubscriberPort;
import com.dubin.sample.domain.event.DomainEvent;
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

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(classes = RedisPatternsTestApplication.class)
@Import(RedisPatternsConfiguration.class)
@Testcontainers
class RedisEventPubSubIT {

    @Container
    static GenericContainer<?> redis = new GenericContainer<>(DockerImageName.parse("redis:7-alpine"))
            .withExposedPorts(6379);

    @DynamicPropertySource
    static void redisProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.data.redis.host", redis::getHost);
        registry.add("spring.data.redis.port", () -> redis.getMappedPort(6379));
    }

    @Autowired
    private EventPublisherPort publisher;

    @Autowired
    private EventSubscriberPort subscriber;

    @Test
    void shouldDeliverPublishedEvent_toSubscriber() throws InterruptedException {
        String channel = "test.channel." + System.nanoTime();
        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<String> payload = new AtomicReference<>();

        subscriber.subscribe(channel, event -> {
            payload.set(event.getPayload());
            latch.countDown();
        });

        publisher.publish(DomainEvent.of(channel, "ORDER_CREATED", "order-42"));

        assertTrue(latch.await(5, TimeUnit.SECONDS));
        assertEquals("order-42", payload.get());
    }
}
