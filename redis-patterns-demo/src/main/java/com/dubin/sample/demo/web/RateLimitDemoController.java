package com.dubin.sample.demo.web;

import com.dubin.sample.application.ratelimit.RateLimiterPort;
import com.dubin.sample.domain.ratelimit.RateLimitAlgorithm;
import com.dubin.sample.domain.ratelimit.RateLimitResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * REST example comparing token bucket vs sliding window rate limiting.
 */
@RestController
@RequestMapping("/api/v1/demo/rate-limit")
@Tag(name = "Rate Limiting", description = "Token bucket and sliding window algorithms")
public class RateLimitDemoController {

    private final RateLimiterPort rateLimiter;

    public RateLimitDemoController(RateLimiterPort rateLimiter) {
        this.rateLimiter = rateLimiter;
    }

    @GetMapping("/token-bucket")
    @Operation(summary = "Token bucket rate limit check")
    public ResponseEntity<Map<String, Object>> tokenBucket(
            @RequestParam(defaultValue = "demo-client") String clientId,
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(defaultValue = "60") int windowSeconds) {
        return toResponse(clientId, RateLimitAlgorithm.TOKEN_BUCKET, limit, windowSeconds);
    }

    @GetMapping("/sliding-window")
    @Operation(summary = "Sliding window rate limit check")
    public ResponseEntity<Map<String, Object>> slidingWindow(
            @RequestParam(defaultValue = "demo-client") String clientId,
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(defaultValue = "60") int windowSeconds) {
        return toResponse(clientId, RateLimitAlgorithm.SLIDING_WINDOW, limit, windowSeconds);
    }

    private ResponseEntity<Map<String, Object>> toResponse(String clientId, RateLimitAlgorithm algorithm,
                                                           int limit, int windowSeconds) {
        RateLimitResult result = rateLimiter.check(clientId, algorithm, limit, windowSeconds);
        Map<String, Object> body = Map.of(
                "clientId", clientId,
                "algorithm", algorithm.name(),
                "allowed", result.allowed(),
                "remaining", result.remaining(),
                "retryAfterMs", result.retryAfterMs());
        return result.allowed() ? ResponseEntity.ok(body) : ResponseEntity.status(429).body(body);
    }
}
