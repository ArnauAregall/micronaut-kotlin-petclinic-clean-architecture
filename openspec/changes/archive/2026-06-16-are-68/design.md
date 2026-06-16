## Context

The project uses `confluentinc/cp-kafka:latest` in 4 locations: 1 docker-compose file and 3 Testcontainers application-test.yml files. The `:latest` tag causes non-reproducible builds — upstream publishes breaking changes without notice, and the April 2024 compatible version is no longer what `:latest` resolves to as of June 2026.

## Goals / Non-Goals

**Goals:**
- Pin all 4 references to `confluentinc/cp-kafka:7.6.0`
- Add comments explaining the version choice
- Zero remaining `cp-kafka:latest` references anywhere in the repo
- All integration tests pass with the pinned image

**Non-Goals:**
- Pinning other Docker images (zookeeper, postgres, redis, keycloak, akhq, service images)
- Upgrading Kafka client libraries or application code
- Changing Kafka broker configuration

## Decisions

| Decision | Choice | Rationale |
|----------|--------|-----------|
| Version tag | `7.6.0` | Stable CP release from March 2024, compatible with this project's April 2024 baseline. Avoids digest-only pinning which impairs human readability. |
| Comment style | Inline YAML comment | Minimal diff, self-documenting, readable. |

## Risks / Trade-offs

- [Version 7.6.0 may eventually be removed from Docker Hub] → Mitigation: use a widely-adopted major.minor tag that registries typically preserve indefinitely. If unavailable, fall back to pulling from a mirror or pre-cached CI image.
- [Hardcoded version requires manual updates] → Mitigation: this is intentional — pinning is the goal. Updates should be deliberate version bumps, not silent `:latest` drift.
