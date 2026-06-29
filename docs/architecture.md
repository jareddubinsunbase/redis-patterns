# Architecture

## Module Diagram

```mermaid
flowchart TB
    subgraph demo [redis-patterns-demo]
        Controllers[Demo Controllers]
        Services[ProductCatalogService]
    end

    subgraph application [redis-patterns-application]
        CachePort[DistributedCachePort]
        LockPort[DistributedLockPort]
        RatePort[RateLimiterPort]
        PubPort[EventPublisherPort]
        SubPort[EventSubscriberPort]
    end

    subgraph infrastructure [redis-patterns-infrastructure]
        RedisCache[RedisDistributedCache]
        RedisLock[RedisDistributedLock]
        RedisRate[RedisRateLimiter]
        RedisPub[RedisEventPublisher]
        RedisSub[RedisEventSubscriber]
        Lua[Lua Scripts]
    end

    Redis[(Redis 7)]

    Controllers --> Services
    Services --> CachePort
    Controllers --> LockPort
    Controllers --> RatePort
    Controllers --> PubPort
    CachePort --> RedisCache
    LockPort --> RedisLock
    RatePort --> RedisRate
    PubPort --> RedisPub
    SubPort --> RedisSub
    RedisCache --> Redis
    RedisLock --> Lua
    RedisRate --> Lua
    RedisPub --> Redis
    RedisSub --> Redis
```

## Key Design Decisions

- **Ports in application module** — consumers depend on interfaces, not Lettuce/RedisTemplate
- **Lua for atomicity** — lock release, token bucket, sliding window run as single server-side scripts
- **JSON serialization** — human-readable cache values and events in `redis-cli`
- **`RedisPatternsConfiguration`** — one `@Import` enables all beans for Spring Boot consumers

## Data Flow — Rate Limit Check

```mermaid
sequenceDiagram
    participant API
    participant RateLimiterPort
    participant Lua
    participant Redis

    API->>RateLimiterPort: check(clientId, TOKEN_BUCKET, 10, 60)
    RateLimiterPort->>Redis: EVAL token_bucket.lua
    Redis->>Lua: atomic refill + decrement
    Lua-->>RateLimiterPort: [allowed, remaining|retryMs]
    RateLimiterPort-->>API: RateLimitResult
```

See [pattern-selection.md](pattern-selection.md) for when to use each pattern.
