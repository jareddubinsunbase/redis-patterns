# When Should an Architect Choose Each Pattern?

This guide helps Principal/Senior architects decide **which Redis pattern fits which problem** — and when **not** to use Redis at all.

---

## Distributed Cache

### Choose when

- Read-heavy workloads with **tolerable staleness** (product catalog, config, reference data)
- Repeated expensive queries (DB joins, external API calls) dominate latency
- Multiple app instances need a **shared** cache (not local Caffeine-only)
- You can define clear **TTL** and **invalidation** rules on writes

### Do not choose when

- **Strong consistency** is required on every read (use DB read-through with transactional cache or skip cache)
- Data is user-specific and highly volatile with no safe TTL
- Working set exceeds Redis memory — cache churn causes thrashing

### Library features

- `DistributedCachePort.get/put` with `Duration` TTL
- `evict(key)` and `evictByPrefix(prefix)` for targeted invalidation

### Alternatives

| Alternative | Trade-off |
|-------------|-----------|
| Local cache (Caffeine) | Faster, but inconsistent across nodes |
| CDN / HTTP cache | Better for static assets and public GET APIs |
| Database read replicas | Stronger consistency, higher latency |

---

## Distributed Locking

### Choose when

- **Exactly-one** processing is required across nodes (scheduled jobs, invoice generation)
- Preventing duplicate side effects (double payment, duplicate emails)
- Critical sections are **short** (seconds, not minutes)
- You accept **TTL-based** lock expiry as a safety net (not a lease renewal system)

### Do not choose when

- Long-running work — lock TTL may expire mid-task; use a job queue with consumer ack instead
- High-contention hot keys — threads spin waiting; use partitioning or queue-based serialization
- Cross-datacenter coordination — Redis lock latency and partition behavior add risk

### Library features

- `SET key token NX EX ttl` acquire
- Lua compare-and-delete release (owner token prevents accidental unlock)
- `DistributedLockService.executeWithLock` with **wait timeout** and guaranteed release

### Alternatives

| Alternative | Trade-off |
|-------------|-----------|
| Database `SELECT FOR UPDATE` | Simpler ops, poor horizontal scale |
| SQS / Kafka partition key | Better for async pipelines |
| Redisson watchdog | Auto-renewal for longer tasks |

---

## Rate Limiting — Token Bucket

### Choose when

- You need **burst tolerance** (allow short spikes above steady rate)
- API traffic is uneven but average rate matters (mobile clients, batch uploads)
- Smooth refill over time is acceptable

### Algorithm behavior (this library)

- Capacity = `limit` tokens; refill rate = `limit / windowSeconds` per second
- Atomic Lua script — safe under concurrent requests from many JVMs

### Do not choose when

- Hard per-minute quotas with **no burst** allowed (prefer sliding window)
- Global fairness across heterogeneous clients without per-client keys

---

## Rate Limiting — Sliding Window

### Choose when

- Strict **rolling window** enforcement (`N requests per 60 seconds` right now)
- Abuse prevention where bursts at window boundaries must not double throughput
- Per-API-key or per-IP throttling on public endpoints

### Algorithm behavior (this library)

- Redis sorted set stores request timestamps; old entries trimmed each check
- Returns `retryAfterMs` when denied — clients can back off

### Do not choose when

- You only need coarse daily quotas (use fixed window counter or billing system)
- Memory per key is a concern at very high cardinality (millions of unique clients)

### Token bucket vs sliding window (summary)

| Criterion | Token bucket | Sliding window |
|-----------|--------------|----------------|
| Burst handling | Allows controlled bursts | Strict rolling cap |
| Memory | Low (hash per key) | Higher (ZSET per key) |
| Boundary exploit | Possible at refill edges | Minimal |
| Best for | APIs with natural bursts | Public APIs, abuse prevention |

---

## Pub/Sub

### Choose when

- **Fire-and-forget** notifications between services (cache invalidation broadcasts, live dashboards)
- Low-latency fan-out to many subscribers on the same channel
- Message loss on disconnect is **acceptable** (subscribers can miss messages while offline)

### Do not choose when

- Guaranteed delivery required — use **Redis Streams**, Kafka, or RabbitMQ
- Message replay / consumer groups needed
- Long-term event log / event sourcing

### Library features

- `EventPublisherPort.publish(DomainEvent)`
- `EventSubscriberPort.subscribe(channel, handler)` with JSON payload

### Alternatives

| Alternative | Trade-off |
|-------------|-----------|
| Redis Streams | Persistence, consumer groups, replay |
| Kafka | Durability, scale, operational cost |
| Spring ApplicationEvent | In-process only, no cross-service |

---

## Decision Flowchart

```mermaid
flowchart TD
    start[Need shared Redis capability?]
    start --> cache{Read-heavy shared data?}
    cache -->|yes| useCache[Use Distributed Cache]
    cache -->|no| lock{Prevent duplicate work?}
    lock -->|yes| useLock[Use Distributed Lock]
    lock -->|no| rate{Throttle requests?}
    rate -->|yes| burst{Burst tolerance needed?}
    burst -->|yes| useTB[Token Bucket]
    burst -->|no| useSW[Sliding Window]
    rate -->|no| pub{Notify other services?}
    pub -->|yes| durable{Must not lose messages?}
    durable -->|yes| useKafka[Use Kafka/Streams]
    durable -->|no| usePubSub[Use Redis Pub/Sub]
    pub -->|no| reconsider[Reconsider Redis vs other store]
```

---

## Cross-Cutting Architect Concerns

| Concern | Recommendation |
|---------|----------------|
| **Single Redis vs Cluster** | Start single instance for dev; production use Cluster or Sentinel for HA |
| **Key naming** | Prefix by pattern: `cache:`, `lock:`, `rate:tb:`, `rate:sw:` (built into this library) |
| **Failure mode** | Library throws `RedisUnavailableException` — callers should fail closed (rate limit) or degrade (cache miss → DB) |
| **Observability** | Log cache hit/miss, lock wait, rate limit denials; add Micrometer in production |
| **Security** | TLS + AUTH in production; never expose Redis publicly |

See [performance.md](performance.md) for benchmark methodology and [testing.md](testing.md) for failure scenario coverage.
