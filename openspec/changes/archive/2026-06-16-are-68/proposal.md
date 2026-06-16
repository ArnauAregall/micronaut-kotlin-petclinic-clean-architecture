## Why

The project uses `confluentinc/cp-kafka:latest` in docker-compose files and Testcontainers configuration, which is inherently unsafe. The setup that worked in April 2024 is now broken as of June 2026 due to uncontrolled upstream image updates. This causes non-reproducible builds and unexpected breakages in local development, CI pipelines, and integration tests.

## What Changes

- Replace all 4 occurrences of `confluentinc/cp-kafka:latest` across the repository with a pinned version tag `7.6.0` (the stable release compatible with this project as of April 2024)
- Add brief code comments near each pinned reference explaining the rationale for the chosen version
- Verify zero remaining references to the floating `:latest` tag exist anywhere in the codebase
- Confirm integration tests pass with the pinned image

## Capabilities

### New Capabilities
- `pin-kafka-image`: Pin the confluentinc/cp-kafka Docker image to a specific stable version across all docker-compose files, Testcontainers configurations, and related files

### Modified Capabilities
- None — this is an infrastructure/dependency change, not a capability-level requirement change

## Impact

- `docker-compose.yml`: Kafka service image tag changed from `:latest` to `:7.6.0`
- `identity-service/src/test/resources/application-test.yml`: Testcontainers Kafka image pinned
- `pet-service/src/test/resources/application-test.yml`: Testcontainers Kafka image pinned
- `vet-service/src/test/resources/application-test.yml`: Testcontainers Kafka image pinned
- All existing integration tests must continue to pass with the pinned image
- Docker Compose local dev setup must start a healthy Kafka broker without errors
