## Why

Weight is a critical health indicator for pets, but the system has no way to record or track it. Vets need to log weight at each visit and observe trends over time to assess a pet's health.

## What Changes

- Add a `PetWeightMeasurement` domain model to the pet-service representing a single weight entry (kg + date) linked to a pet.
- Introduce `LogPetWeightUseCase` to persist a new weight measurement for a pet.
- Introduce `GetPetWeightHistoryUseCase` to retrieve all weight measurements for a pet in chronological order.
- Expose a new REST endpoint `POST /api/pets/{id}/weights` (vet/admin only) to log a weight measurement.
- Expose a new REST endpoint `GET /api/pets/{id}/weights` to retrieve the full weight history.
- Include the most recent weight (value + date) in the existing `GET /api/pets/{id}` response (`PetResponse`).
- Add a `V2__create-pet-weight-measurement.sql` Flyway migration for the new `pet_weight_measurement` table.

## Capabilities

### New Capabilities

- `pet-weight-history`: Log weight measurements (kg + date) for a pet and retrieve the full chronological history; most recent weight is surfaced on the pet profile.

### Modified Capabilities

## Impact

- **pet-service** domain, application, and infrastructure layers.
- New `pet_weight_measurement` database table in the pet-service PostgreSQL schema.
- `PetResponse` DTO gains an optional `latest_weight` field.
- REST API: two new endpoints under `/api/pets/{id}/weights`.
- Authorization: weight logging restricted to `vet` and `admin` roles (same pattern as pet creation/deletion).
