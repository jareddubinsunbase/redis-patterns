# Deployment

## Docker Compose

```bash
docker compose up --build
```

Demo API: http://localhost:8081

## Environment

| Variable | Default | Description |
|----------|---------|-------------|
| `SPRING_DATA_REDIS_HOST` | localhost | Redis hostname |
| `SPRING_DATA_REDIS_PORT` | 6379 | Redis port |
| `REDIS_PATTERNS_CACHE_NAMESPACE` | demo-cache | Cache key prefix |

## Cloud Redis (ElastiCache, Azure Cache, Memorystore)

- Enable **TLS** and **AUTH token**
- Use same VPC/subnet as application tier
- Configure connection timeout (`spring.data.redis.timeout`)
- For **Cluster mode**: extend configuration with `RedisClusterConfiguration` (future enhancement)

## HA Notes

| Pattern | HA consideration |
|---------|------------------|
| Cache | Treat as disposable; rebuild on failover |
| Lock | TTL prevents deadlocks if node dies mid-hold |
| Rate limit | Counters reset on failover — brief over-admission possible |
| Pub/Sub | Subscribers reconnect; messages during partition may be lost |

## Health

```bash
curl http://localhost:8081/actuator/health
```

Add custom health indicator for Redis ping in production deployments.
