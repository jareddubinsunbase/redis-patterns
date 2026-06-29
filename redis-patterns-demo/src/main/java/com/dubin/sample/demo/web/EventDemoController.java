package com.dubin.sample.demo.web;

import com.dubin.sample.application.event.EventPublisherPort;
import com.dubin.sample.domain.event.DomainEvent;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * REST example for Redis Pub/Sub event publishing.
 */
@RestController
@RequestMapping("/api/v1/demo/events")
@Tag(name = "Pub/Sub", description = "Event publishing and subscribers")
public class EventDemoController {

    private final EventPublisherPort eventPublisher;

    public EventDemoController(EventPublisherPort eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    @PostMapping("/publish")
    @Operation(summary = "Publish event to Redis channel")
    public ResponseEntity<Map<String, String>> publish(@RequestBody PublishEventRequest request) {
        eventPublisher.publish(DomainEvent.of(request.channel(), request.type(), request.payload()));
        return ResponseEntity.accepted().body(Map.of(
                "status", "published",
                "channel", request.channel(),
                "type", request.type()));
    }

    public record PublishEventRequest(String channel, String type, String payload) {
    }
}
