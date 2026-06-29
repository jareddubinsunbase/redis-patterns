# Testing Strategy

## Test Pyramid

| Layer | Tests | Focus |
|-------|-------|-------|
| Unit | (minimal — logic in Lua) | Domain result types |
| Integration | `*IT.java` with Testcontainers Redis | Each pattern end-to-end |
| Failure | `RedisFailureScenarioTest` | Unreachable Redis → `RedisUnavailableException` |
| Benchmark | `RedisCacheBenchmarkIT` | Throughput regression |
| Demo | `RedisPatternsDemoApplicationIT` | Full Spring context |

## Integration Tests

| Class | Validates |
|-------|-----------|
| `RedisDistributedCacheIT` | TTL put/get, prefix eviction |
| `RedisDistributedLockIT` | Acquire, reject double acquire, executeWithLock |
| `RedisRateLimiterIT` | Token bucket and sliding window limits |
| `RedisEventPubSubIT` | Publish → subscriber delivery |

## Failure Scenarios

`RedisFailureScenarioTest` connects to port **6399** (no server) and asserts cache operations throw `RedisUnavailableException`.

**Architect guidance:** Production services should:

- **Cache:** Catch exception → fall back to database
- **Lock:** Fail the operation (do not run unprotected)
- **Rate limit:** Fail closed (deny) for abuse-sensitive APIs; fail open only with explicit business approval
- **Pub/Sub:** Retry publish with backoff or dead-letter queue

## Running Tests

```bash
# All modules
mvn verify

# Infrastructure only
mvn -pl redis-patterns-infrastructure test

# Benchmark only
mvn -pl redis-patterns-infrastructure test -Dtest=RedisCacheBenchmarkIT
```

## CI

Portfolio GitHub Actions runs `mvn verify` for `redis-patterns` including Testcontainers (requires Docker on runner).
