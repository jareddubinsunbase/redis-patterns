package com.dubin.sample.application.event;

import com.dubin.sample.domain.event.DomainEvent;

/** Publishes domain events to Redis Pub/Sub channels. */
public interface EventPublisherPort {

    void publish(DomainEvent event);
}
