# Performance Documentation

## Benchmark Tests

The library includes `RedisCacheBenchmarkIT` (`@Tag("benchmark")`) which executes **2,000 put + 2,000 get** operations against Testcontainers Redis.

Run:

```bash
mvn -pl redis-patterns-infrastructure test -Dtest=RedisCacheBenchmarkIT
```

Output example:

```
BENCHMARK cache put+get: 4000 ops in 850 ms (4706 ops/sec)
```

> Actual numbers vary by CPU, Docker overhead, and CI runner. The test asserts **> 500 ops/sec** as a regression floor.

## Expected Latency (order of magnitude)

| Operation | Typical LAN latency | Notes |
|-----------|---------------------|-------|
| Cache GET (hit) | 0.5–2 ms | JSON parse adds ~0.1 ms for small payloads |
| Cache PUT + TTL | 0.5–2 ms | |
| Lock acquire (uncontended) | 0.5–2 ms | Single `SET NX` |
| Lock acquire (contended) | wait timeout bound | Poll interval 50 ms in `DistributedLockService` |
| Token bucket check | 1–3 ms | Lua script round-trip |
| Sliding window check | 1–4 ms | ZSET operations heavier than hash |
| Pub/Sub publish | 0.5–2 ms | Delivery to subscribers is async |

## Scaling Considerations

### Cache

- **Memory:** Size working set; set sensible TTLs; monitor `used_memory`
- **Hot keys:** Shard key space (`product:{shard}:{id}`) for extreme QPS
- **Invalidation:** Prefer prefix evict over `KEYS` in production — consider Redis SCAN in high-cardinality deployments

### Locks

- Keep TTL > max task duration or use lease renewal (future enhancement)
- Avoid locking coarse keys (`global:batch`) — partition by tenant/date

### Rate limiting

- **Cardinality:** Each client ID is one Redis key — plan memory for peak unique clients
- **Token bucket:** Lower memory per key; better for high cardinality
- **Sliding window:** More accurate; use when client count is bounded or sharded

### Pub/Sub

- Not durable — do not use for financial events
- Subscribers must keep up or messages buffer in Redis output buffer (risk of disconnect)

## Redis Failure Impact

| Pattern | When Redis is down |
|---------|-------------------|
| Cache | Degrade to source (DB/API); `RedisUnavailableException` if no fallback |
| Lock | Fail operation — do not proceed without lock |
| Rate limit | Fail closed (deny) or open (allow) — business decision; library throws |
| Pub/Sub | Publish fails; subscribers idle |

See `RedisFailureScenarioTest` for connection failure behavior.

## Production Tuning

```yaml
spring:
  data:
    redis:
      timeout: 2000ms
      lettuce:
        pool:
          max-active: 16
          max-idle: 8
```

- Co-locate app and Redis in same AZ/region
- Use connection pooling (Lettuce pool) under high concurrency
- Enable Redis persistence (AOF) only if using Redis for non-cache durable data

## CI vs Bare Metal

GitHub Actions benchmarks run inside Docker-in-Docker and report **lower throughput** than bare-metal production. Use CI benchmarks for **regression detection**, not capacity planning.

For capacity planning, run benchmarks against your target Redis deployment (ElastiCache, Memorystore, self-hosted Cluster).
