# Redis Patterns

Reusable Java library demonstrating enterprise Redis patterns — distributed cache, locks, rate limiting, and pub/sub — with a Spring Boot demo application.

## Business Problem

Teams adopt Redis for multiple use cases but often re-implement each pattern inconsistently. This library provides **tested abstractions** (ports + Redis/Lua adapters) so architects can standardize caching, coordination, throttling, and messaging across microservices.

## Modules

| Module | Purpose |
|--------|---------|
| `redis-patterns-domain` | Result types, exceptions (`LockHandle`, `RateLimitResult`) |
| `redis-patterns-application` | Port interfaces + `DistributedLockService` orchestration |
| `redis-patterns-infrastructure` | Redis implementations, Lua scripts, `@Configuration` |
| `redis-patterns-demo` | Example Spring Boot app (port **8081**) |

## Patterns Provided

| Pattern | Port | Implementation |
|---------|------|----------------|
| Distributed cache | `DistributedCachePort` | TTL, single-key evict, prefix invalidation |
| Distributed lock | `DistributedLockPort` | `SET NX EX` + Lua safe release |
| Rate limiting | `RateLimiterPort` | Token bucket & sliding window (Lua) |
| Pub/Sub | `EventPublisherPort` / `EventSubscriberPort` | JSON events over Redis channels |

## Quick Start

```bash
cd redis-patterns
docker compose up -d redis
mvn -pl redis-patterns-demo -am spring-boot:run
```

- Swagger UI: http://localhost:8081/swagger-ui.html
- Health: http://localhost:8081/actuator/health

### Enable in your Spring Boot app

```java
@SpringBootApplication
@Import(RedisPatternsConfiguration.class)
public class MyApplication { }
```

Inject ports:

```java
@Service
class OrderService {
    private final DistributedCachePort cache;
    private final DistributedLockService locks;
    private final RateLimiterPort rateLimiter;
    // ...
}
```

## Demo API Examples

```bash
# Cache-aside product lookup
curl http://localhost:8081/api/v1/demo/cache/products/SKU-100

# Distributed lock
curl -X POST http://localhost:8081/api/v1/demo/locks/report-2024/process

# Token bucket rate limit
curl "http://localhost:8081/api/v1/demo/rate-limit/token-bucket?clientId=api-user&limit=10"

# Publish event
curl -X POST http://localhost:8081/api/v1/demo/events/publish \
  -H "Content-Type: application/json" \
  -d '{"channel":"demo.events","type":"ORDER_CREATED","payload":"order-99"}'
```

## When to Choose Each Pattern

See **[docs/pattern-selection.md](docs/pattern-selection.md)** — architect decision guide.

## Documentation

| Doc | Contents |
|-----|----------|
| [architecture.md](docs/architecture.md) | Components, data flow |
| [pattern-selection.md](docs/pattern-selection.md) | **When should an architect choose each pattern?** |
| [performance.md](docs/performance.md) | Benchmarks, latency, scaling notes |
| [testing.md](docs/testing.md) | Test strategy, failure scenarios |
| [deployment.md](docs/deployment.md) | Docker, Redis HA considerations |

## Testing

```bash
mvn verify
```

Includes integration tests (Testcontainers), failure scenario tests, and cache throughput benchmarks.

## Technology

- Java 17, Spring Boot 3.3, Spring Data Redis (Lettuce)
- Lua scripts for atomic lock release, rate limiting
- JUnit 5, Testcontainers

## Future Enhancements

- Redisson-compatible lock lease renewal (watchdog)
- Redis Cluster / Sentinel configuration
- Reactive (WebFlux) adapters
- Micrometer metrics per pattern
