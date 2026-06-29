package com.dubin.sample.infrastructure.config;

import com.dubin.sample.application.cache.DistributedCachePort;
import com.dubin.sample.application.event.EventPublisherPort;
import com.dubin.sample.application.event.EventSubscriberPort;
import com.dubin.sample.application.lock.DistributedLockPort;
import com.dubin.sample.application.lock.DistributedLockService;
import com.dubin.sample.application.ratelimit.RateLimiterPort;
import com.dubin.sample.infrastructure.cache.RedisDistributedCache;
import com.dubin.sample.infrastructure.event.RedisEventPublisher;
import com.dubin.sample.infrastructure.event.RedisEventSubscriber;
import com.dubin.sample.infrastructure.lock.RedisDistributedLock;
import com.dubin.sample.infrastructure.ratelimit.RedisRateLimiter;
import com.dubin.sample.infrastructure.support.RedisSupport;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;

import java.util.List;

/**
 * Auto-wires Redis pattern beans for library consumers.
 *
 * <p><strong>Why:</strong> Single {@code @Import(RedisPatternsConfiguration.class)} enables all
 * patterns in a Spring Boot application without manual bean registration.
 */
@Configuration
public class RedisPatternsConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public ObjectMapper redisPatternsObjectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        return mapper;
    }

    @Bean
    @ConditionalOnMissingBean
    public StringRedisTemplate stringRedisTemplate(RedisConnectionFactory factory) {
        return new StringRedisTemplate(factory);
    }

    @Bean
    @ConditionalOnMissingBean
    public RedisMessageListenerContainer redisMessageListenerContainer(RedisConnectionFactory factory) {
        RedisMessageListenerContainer container = new RedisMessageListenerContainer();
        container.setConnectionFactory(factory);
        return container;
    }

    @Bean
    public DefaultRedisScript<Long> releaseLockScript() {
        return RedisSupport.longScript("redis/release_lock.lua");
    }

    @Bean
    public DefaultRedisScript<List<Long>> tokenBucketScript() {
        return RedisSupport.longListScript("redis/token_bucket.lua");
    }

    @Bean
    public DefaultRedisScript<List<Long>> slidingWindowScript() {
        return RedisSupport.longListScript("redis/sliding_window.lua");
    }

    @Bean
    @ConditionalOnMissingBean
    public DistributedCachePort distributedCachePort(StringRedisTemplate redis,
                                                     ObjectMapper objectMapper,
                                                     @Value("${redis.patterns.cache.namespace:cache}") String namespace) {
        return new RedisDistributedCache(redis, objectMapper, namespace);
    }

    @Bean
    @ConditionalOnMissingBean
    public DistributedLockPort distributedLockPort(StringRedisTemplate redis,
                                                   DefaultRedisScript<Long> releaseLockScript) {
        return new RedisDistributedLock(redis, releaseLockScript);
    }

    @Bean
    @ConditionalOnMissingBean
    public DistributedLockService distributedLockService(DistributedLockPort lockPort) {
        return new DistributedLockService(lockPort);
    }

    @Bean
    @ConditionalOnMissingBean
    public RateLimiterPort rateLimiterPort(StringRedisTemplate redis,
                                           DefaultRedisScript<List<Long>> tokenBucketScript,
                                           DefaultRedisScript<List<Long>> slidingWindowScript) {
        return new RedisRateLimiter(redis, tokenBucketScript, slidingWindowScript);
    }

    @Bean
    @ConditionalOnMissingBean
    public EventPublisherPort eventPublisherPort(StringRedisTemplate redis, ObjectMapper objectMapper) {
        return new RedisEventPublisher(redis, objectMapper);
    }

    @Bean
    @ConditionalOnMissingBean
    public EventSubscriberPort eventSubscriberPort(RedisMessageListenerContainer container,
                                                   ObjectMapper objectMapper) {
        return new RedisEventSubscriber(container, objectMapper);
    }
}
