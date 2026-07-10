## Context

The pet-service is built on Clean Architecture (hexagonal) with Micronaut, Kotlin, and a reactive R2DBC/PostgreSQL stack. The `Pet` domain model currently holds `id`, `type`, `name`, `birthDate`, and an optional `owner`. There is no concept of weight anywhere in the domain, persistence, or API.

The change adds first-class weight measurement tracking: a new `PetWeightMeasurement` aggregate, two use cases, two REST endpoints, a Flyway migration, and an enhancement to the existing pet load response.

## Goals / Non-Goals

**Goals:**
- Allow authenticated users to log a weight measurement (kg + date) for a pet.
- Return the full chronological weight history for a pet.
- Surface the most recent weight on the existing pet profile endpoint (`GET /api/pets/{id}`).
- Stay within the existing Clean Architecture layers and reactive programming model.

**Non-Goals:**
- Weight trend analysis, alerts, or graphing.
- Weight unit conversion (kg is the sole unit).
- Enforcing role-based access beyond what the existing security intercept-url-map already provides (all `/api/**` requires `isAuthenticated()`).
- Paginating the weight history (expected volume per pet is small).

## Decisions

### 1. Separate `pet_weight_measurement` table (not a JSON column on `pet`)

Separate rows allow efficient sorting, future querying (e.g., range queries), and avoid unbounded growth of the `pet` row. A JSON column would be simpler to implement but harder to query and migrate.

**Alternative considered:** Embed weight history as a JSONB column on the `pet` table. Rejected because it makes chronological queries awkward and blocks future aggregation use cases.

### 2. New `PetWeightMeasurement` domain model in pet-service domain layer

Weight is a property of a pet's health record, not of the pet's identity. It is modelled as a value-scoped entity (`PetWeightMeasurementId` + `petId` + `weightInKg` + `measuredOn`). Stored separately, looked up by `petId`.

### 3. Two new use case interfaces + implementations

- `LogPetWeightInputPort` / `LogPetWeightUseCase`: validates and persists a new measurement.
- `GetPetWeightHistoryInputPort` / `GetPetWeightHistoryUseCase`: returns all measurements for a pet, sorted by `measuredOn` ascending.

These follow the exact pattern of existing use cases (`CreatePetUseCase`, `LoadPetUseCase`, etc.).

### 4. New output port `PetWeightMeasurementOutputPort` + R2DBC adapter

A dedicated port and adapter keeps the persistence concern out of the domain. The existing `PetPersistenceAdapter` is not modified; a new `PetWeightMeasurementPersistenceAdapter` handles weight CRUD.

### 5. Most recent weight enriched at the use-case / response-mapping level

`GetPetWeightHistoryUseCase` returns measurements ordered ascending. The `LoadPetUseCase` will NOT be changed; instead the HTTP mapper enriches `PetResponse` with the latest weight by calling `GetPetWeightHistoryInputPort` and taking the last element. This avoids coupling the `Pet` domain model to weight data.

**Alternative considered:** Query the DB for only the latest measurement in a single join. Simpler query, but requires a DB-layer dependency on weight inside the pet persistence adapter. Rejected to keep adapters decoupled.

### 6. Two new REST endpoints under `/api/pets/{id}/weights`

- `POST /api/pets/{id}/weights` — log a weight measurement (body: `{ "weight_kg": 4.2, "measured_on": "2026-07-02" }`), returns 201 with the created measurement.
- `GET /api/pets/{id}/weights` — retrieve the full history, returns 200 with an array ordered by date ascending.

`GET /api/pets/{id}` response gains an optional `latest_weight` object `{ "weight_kg": ..., "measured_on": ... }`.

### 7. Flyway migration `V2__create-pet-weight-measurement.sql`

New table in the `pet-service` schema:
```sql
CREATE TABLE IF NOT EXISTS "pet_weight_measurement" (
    id          UUID        NOT NULL,
    pet_id      UUID        NOT NULL REFERENCES pet(id) ON DELETE CASCADE,
    weight_kg   NUMERIC(5,2) NOT NULL,
    measured_on DATE        NOT NULL,
    PRIMARY KEY (id)
);
```
`ON DELETE CASCADE` ensures measurements are removed when a pet is deleted, matching the existing delete-pet behavior.

## Risks / Trade-offs

- **N+1 on pet load**: `GET /api/pets/{id}` will now query the weight table. For single pet load this is acceptable (one extra reactive query). If the `GET /api/pets` search endpoint also needs latest weight in future, a join will be required → tracked as an open question.
- **No weight deletion**: The design does not expose a delete endpoint for individual measurements. Deleting the pet cascades anyway. If corrections are needed, that is a future concern.
- **Numeric precision**: `NUMERIC(5,2)` supports weights up to 999.99 kg. Sufficient for any pet.

## Migration Plan

1. Deploy the new migration (`V2__create-pet-weight-measurement.sql`). No existing data is affected.
2. Deploy the updated pet-service. New endpoints become available immediately.
3. Rollback: drop the `pet_weight_measurement` table and redeploy the previous JAR. `PetResponse.latestWeight` would revert to absent.

## Open Questions

- Should `GET /api/pets` (paginated search) also include `latest_weight` per pet? Requires a join or N sub-queries. Deferred to a future ticket.
- Should weight logging be restricted to specific Keycloak roles (`vet`, `admin`) via `intercept-url-map` or `@Secured`? The current codebase applies only `isAuthenticated()` globally. Left as a follow-up security hardening task.
