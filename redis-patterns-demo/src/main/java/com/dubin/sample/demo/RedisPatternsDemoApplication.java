package com.dubin.sample.demo;

import com.dubin.sample.infrastructure.config.RedisPatternsConfiguration;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;

/**
 * Demo application exercising all Redis patterns from the library.
 *
 * <p><strong>Why:</strong> Runnable reference for portfolio reviewers — each controller maps
 * to one pattern documented in {@code docs/pattern-selection.md}.
 */
@SpringBootApplication
@Import(RedisPatternsConfiguration.class)
public class RedisPatternsDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(RedisPatternsDemoApplication.class, args);
    }
}
