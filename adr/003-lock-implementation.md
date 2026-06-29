# ADR 003: Lock Implementation

## Status

Accepted

## Decision

Use Redis `SET key token NX EX ttl` with **Lua compare-and-delete** release. Owner token is UUID per acquisition.

## Rationale

Simple, widely understood pattern suitable for portfolio and short critical sections. Avoids Redisson dependency while demonstrating safe unlock semantics.

## Consequences

No automatic lease renewal — long tasks must use TTL > max duration or a queue-based approach instead.
