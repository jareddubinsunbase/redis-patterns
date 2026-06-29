# ADR 002: Rate Limiting Algorithms

## Status

Accepted

## Decision

Implement **both** token bucket and sliding window behind `RateLimiterPort`, selected via `RateLimitAlgorithm` enum.

## Rationale

- Token bucket: burst-friendly API protection
- Sliding window: strict rolling quotas for abuse prevention

Architects choose per endpoint — see [pattern-selection.md](../docs/pattern-selection.md).

## Consequences

Two Lua scripts to maintain; keys prefixed `rate:tb:` and `rate:sw:` to avoid collision.
