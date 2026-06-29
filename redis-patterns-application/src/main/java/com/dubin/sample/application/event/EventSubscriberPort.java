package com.dubin.sample.application.event;

import com.dubin.sample.domain.event.DomainEvent;

import java.util.function.Consumer;

/**
 * Registers subscribers for Redis Pub/Sub channels.
 *
 * <p><strong>Why:</strong> Callback-based API keeps subscription logic in application/demo layer
 * without pulling Spring listeners into the port interface.
 */
public interface EventSubscriberPort {

    void subscribe(String channel, Consumer<DomainEvent> handler);

    void unsubscribe(String channel);
}
