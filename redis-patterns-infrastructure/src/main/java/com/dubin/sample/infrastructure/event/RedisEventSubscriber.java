package com.dubin.sample.infrastructure.event;

import com.dubin.sample.application.event.EventSubscriberPort;
import com.dubin.sample.domain.event.DomainEvent;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

/**
 * Registers {@link MessageListener} adapters for Redis Pub/Sub channels.
 *
 * <p><strong>Why:</strong> Wraps Spring's listener container so demo/application code only
 * supplies a {@code Consumer<DomainEvent>} callback.
 */
public class RedisEventSubscriber implements EventSubscriberPort {

    private static final Logger log = LoggerFactory.getLogger(RedisEventSubscriber.class);

    private final RedisMessageListenerContainer container;
    private final ObjectMapper objectMapper;
    private final Map<String, MessageListener> listeners = new ConcurrentHashMap<>();

    public RedisEventSubscriber(RedisMessageListenerContainer container, ObjectMapper objectMapper) {
        this.container = container;
        this.objectMapper = objectMapper;
    }

    @Override
    public void subscribe(String channel, Consumer<DomainEvent> handler) {
        MessageListener listener = (Message message, byte[] pattern) -> {
            try {
                String body = new String(message.getBody());
                JsonNode node = objectMapper.readTree(body);
                DomainEvent event = new DomainEvent(
                        channel,
                        node.get("type").asText(),
                        node.get("payload").asText(""),
                        Instant.parse(node.get("publishedAt").asText()));
                handler.accept(event);
            } catch (Exception e) {
                log.error("Failed to handle message on channel={}", channel, e);
            }
        };
        listeners.put(channel, listener);
        container.addMessageListener(listener, new ChannelTopic(channel));
        log.info("Subscribed to channel={}", channel);
    }

    @Override
    public void unsubscribe(String channel) {
        MessageListener listener = listeners.remove(channel);
        if (listener != null) {
            container.removeMessageListener(listener, new ChannelTopic(channel));
            log.info("Unsubscribed from channel={}", channel);
        }
    }
}
