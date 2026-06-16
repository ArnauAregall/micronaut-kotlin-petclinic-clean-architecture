## 1. Pin Kafka Image in All Configuration Files

- [x] 1.1 Pin `confluentinc/cp-kafka` in `docker-compose.yml` — replace `:latest` with `:7.6.0` and add rationale comment
- [x] 1.2 Pin `confluentinc/cp-kafka` in `identity-service/src/test/resources/application-test.yml`
- [x] 1.3 Pin `confluentinc/cp-kafka` in `pet-service/src/test/resources/application-test.yml`
- [x] 1.4 Pin `confluentinc/cp-kafka` in `vet-service/src/test/resources/application-test.yml`

## 2. Verification

- [x] 2.1 Search for remaining `cp-kafka:latest` references — confirm zero results
- [ ] 2.2 Run all integration tests to confirm they pass with pinned image
