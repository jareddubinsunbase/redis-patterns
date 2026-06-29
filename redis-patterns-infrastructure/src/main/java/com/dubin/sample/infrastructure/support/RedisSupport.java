package com.dubin.sample.infrastructure.support;

import com.dubin.sample.domain.RedisUnavailableException;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.util.StreamUtils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.function.Supplier;

/**
 * Loads Lua scripts and wraps Redis calls with consistent error translation.
 */
public final class RedisSupport {

    private RedisSupport() {
    }

    public static DefaultRedisScript<List<Long>> longListScript(String classpath) {
        DefaultRedisScript<List<Long>> script = new DefaultRedisScript<>();
        script.setResultType((Class<List<Long>>) (Class<?>) List.class);
        script.setScriptText(loadScript(classpath));
        return script;
    }

    public static DefaultRedisScript<Long> longScript(String classpath) {
        DefaultRedisScript<Long> script = new DefaultRedisScript<>();
        script.setResultType(Long.class);
        script.setScriptText(loadScript(classpath));
        return script;
    }

    public static String loadScript(String classpath) {
        try {
            return StreamUtils.copyToString(new ClassPathResource(classpath).getInputStream(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load Redis script: " + classpath, e);
        }
    }

    public static <T> T execute(Supplier<T> action) {
        try {
            return action.get();
        } catch (Exception e) {
            throw new RedisUnavailableException("Redis operation failed: " + e.getMessage(), e);
        }
    }
}
