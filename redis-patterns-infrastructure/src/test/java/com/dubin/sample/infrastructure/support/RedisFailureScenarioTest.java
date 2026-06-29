package com.dubin.sample.infrastructure.support;

import com.dubin.sample.domain.RedisUnavailableException;
import com.dubin.sample.infrastructure.cache.RedisDistributedCache;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Verifies graceful failure when Redis is unreachable.
 */
class RedisFailureScenarioTest {

    @Test
    void shouldThrowRedisUnavailable_whenConnectionFails() {
        // Point at a port where no Redis is listening
        LettuceConnectionFactory factory = new LettuceConnectionFactory("127.0.0.1", 6399);
        factory.afterPropertiesSet();
        StringRedisTemplate template = new StringRedisTemplate(factory);
        template.afterPropertiesSet();

        RedisDistributedCache cache = new RedisDistributedCache(template, new ObjectMapper(), "fail");

        assertThrows(RedisUnavailableException.class,
                () -> cache.put("key", "value", Duration.ofSeconds(10)));
    }
}
