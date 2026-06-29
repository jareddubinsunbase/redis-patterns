package com.dubin.sample.infrastructure.event;

import com.dubin.sample.application.event.EventPublisherPort;
import com.dubin.sample.domain.event.DomainEvent;
import com.dubin.sample.infrastructure.support.RedisSupport;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;

/**
 * Publishes JSON-serialized {@link DomainEvent} messages to Redis Pub/Sub channels.
 */
public class RedisEventPublisher implements EventPublisherPort {

    private static final Logger log = LoggerFactory.getLogger(RedisEventPublisher.class);

    private final StringRedisTemplate redis;
    private final ObjectMapper objectMapper;

    public RedisEventPublisher(StringRedisTemplate redis, ObjectMapper objectMapper) {
        this.redis = redis;
        this.objectMapper = objectMapper;
    }

    @Override
    public void publish(DomainEvent event) {
        RedisSupport.execute(() -> {
            try {
                String body = objectMapper.writeValueAsString(new EventMessage(
                        event.getType(), event.getPayload(), event.getPublishedAt().toString()));
                redis.convertAndSend(event.getChannel(), body);
                log.info("Published event channel={} type={}", event.getChannel(), event.getType());
            } catch (JsonProcessingException e) {
                throw new IllegalArgumentException("Cannot serialize event", e);
            }
            return null;
        });
    }

    private record EventMessage(String type, String payload, String publishedAt) {
    }
}
