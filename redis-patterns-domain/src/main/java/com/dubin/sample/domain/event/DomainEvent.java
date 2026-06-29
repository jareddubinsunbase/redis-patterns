package com.dubin.sample.domain.event;

import java.time.Instant;
import java.util.Objects;

/**
 * Domain event published over Redis Pub/Sub.
 */
public final class DomainEvent {

    private final String channel;
    private final String type;
    private final String payload;
    private final Instant publishedAt;

    public DomainEvent(String channel, String type, String payload, Instant publishedAt) {
        this.channel = Objects.requireNonNull(channel);
        this.type = Objects.requireNonNull(type);
        this.payload = payload == null ? "" : payload;
        this.publishedAt = Objects.requireNonNull(publishedAt);
    }

    public static DomainEvent of(String channel, String type, String payload) {
        return new DomainEvent(channel, type, payload, Instant.now());
    }

    public String getChannel() {
        return channel;
    }

    public String getType() {
        return type;
    }

    public String getPayload() {
        return payload;
    }

    public Instant getPublishedAt() {
        return publishedAt;
    }
}
