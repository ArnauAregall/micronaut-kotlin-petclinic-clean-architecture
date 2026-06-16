## ADDED Requirements

### Requirement: Pin Kafka Docker image to a specific stable version
The system SHALL use `confluentinc/cp-kafka:7.6.0` instead of `confluentinc/cp-kafka:latest` in all Docker Compose and Testcontainers configurations.

#### Scenario: docker-compose.yml uses pinned tag
- **WHEN** a developer inspects `docker-compose.yml`
- **THEN** the kafka service image SHALL be `confluentinc/cp-kafka:7.6.0`

#### Scenario: Testcontainers uses pinned tag
- **WHEN** integration tests start Kafka via Testcontainers in identity-service, pet-service, and vet-service
- **THEN** the image SHALL be `confluentinc/cp-kafka:7.6.0`

#### Scenario: No remaining :latest references
- **WHEN** a developer searches the repository for `cp-kafka:latest`
- **THEN** zero results SHALL be returned

#### Scenario: Rationale comment present
- **WHEN** a developer views any pinned Kafka image reference
- **THEN** an inline comment SHALL state the rationale for version 7.6.0

#### Scenario: Integration tests pass
- **WHEN** `./gradlew :identity-service:test :pet-service:test :vet-service:test` completes
- **THEN** all Kafka-dependent integration tests SHALL pass

#### Scenario: Docker Compose starts healthy broker
- **WHEN** `docker compose up kafka` runs
- **THEN** the Kafka broker SHALL start without errors
