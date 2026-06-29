# ADR 001: Technology Selection

## Status

Accepted

## Decision

- Java 17, Spring Boot 3.3, Spring Data Redis (Lettuce)
- Lua scripts for atomic multi-step operations
- Jackson JSON for cache values and events
- Testcontainers Redis for integration tests

## Rationale

Lettuce is non-blocking and default in Spring Boot 3. Lua ensures correct rate limits and lock release under concurrency. Testcontainers validates behavior against real Redis, not mocks.
