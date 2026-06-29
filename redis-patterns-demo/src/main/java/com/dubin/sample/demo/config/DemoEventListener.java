package com.dubin.sample.demo.config;

import com.dubin.sample.application.event.EventSubscriberPort;
import com.dubin.sample.domain.event.DomainEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * Example subscriber — stores last received events for demo verification.
 *
 * <p><strong>Why:</strong> Shows how applications register Pub/Sub handlers at startup.
 */
@Component
public class DemoEventListener {

    private static final Logger log = LoggerFactory.getLogger(DemoEventListener.class);
    public static final String DEMO_CHANNEL = "demo.events";

    private final EventSubscriberPort subscriber;
    private final ConcurrentLinkedQueue<DomainEvent> received = new ConcurrentLinkedQueue<>();

    public DemoEventListener(EventSubscriberPort subscriber) {
        this.subscriber = subscriber;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void subscribe() {
        subscriber.subscribe(DEMO_CHANNEL, event -> {
            received.add(event);
            log.info("Received event type={} payload={}", event.getType(), event.getPayload());
        });
    }

    public ConcurrentLinkedQueue<DomainEvent> getReceivedEvents() {
        return received;
    }
}
