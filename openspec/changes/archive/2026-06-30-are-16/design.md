## Context

The pet-service follows a hexagonal (ports & adapters) architecture with Micronaut, Kotlin, and reactive R2DBC against PostgreSQL. The existing Pet aggregate lives in the domain layer; use cases implement input ports and delegate persistence/external calls through output ports. All HTTP responses are Mono/Flux-based. Security is Keycloak OAuth2/JWT; all `/api/**` endpoints already require `isAuthenticated()`.

There is currently no concept of medical history for a pet. Vets and admins need an append-only audit trail of diagnoses, vaccinations, and treatments.

## Goals / Non-Goals

**Goals:**

- Add a `PetMedicalRecord` domain entity (date, type, notes) as a child of `Pet`.
- Expose `POST /api/pets/{petId}/medical-records` (create) and `GET /api/pets/{petId}/medical-records` (query, reverse-chrono, optional date-range).
- Reject all mutating requests (PATCH, PUT, DELETE) on medical records at the HTTP layer with `405 Method Not Allowed`.
- Enforce that only `VET` and `ADMIN` roles can create or read records; all others receive `403 Forbidden`.
- Validate required fields (`date`, `type`, `notes`) and ensure `from` ≤ `to` on query parameters.
- Guarantee immutability at the database level (no `UPDATE`/`DELETE` grants on the table via Flyway migration).

**Non-Goals:**

- Soft-delete or archival of medical records.
- Bulk import of historical records.
- Pagination of medical records (simple list is sufficient for MVP).
- Exposing medical records outside the pet-service (no inter-service events for now).

## Decisions

### 1. Medical records live under `/api/pets/{petId}/medical-records` (not under vets)

**Decision**: Route is `pet-centric`, not `vet-centric`.

**Rationale**: A medical record is an attribute of a pet, not of a vet. Nesting under `/api/vets/{vetId}/pets/{petId}/…` would couple read access to the vet that created the record, preventing admins or other vets from querying the same history. The ticket's acceptance criteria say "administrator viewing a pet's profile" — this implies pet-centric addressing.

**Alternatives considered**: `/api/vets/{vetId}/pets/{petId}/medical-records` — rejected because it implies vet ownership of records.

---

### 2. Immutability enforced at three layers: HTTP, service, and database

**Decision**: HTTP layer returns `405` for PATCH/PUT/DELETE; service layer has no update/delete use cases; Flyway migration revokes `UPDATE` and `DELETE` on the `pet_medical_records` table and adds a PostgreSQL trigger that raises an exception on any attempted row mutation.

**Rationale**: Defence-in-depth. A bug in the application layer or a direct DB connection must not be able to corrupt the audit trail. The ticket explicitly requires "a database-level constraint as a second line of defence."

**Alternatives considered**: Application-only enforcement — rejected because it provides weaker audit guarantees.

---

### 3. Date-range filtering applied in the SQL query

**Decision**: The R2DBC repository method accepts optional `from`/`to` `LocalDate` parameters and issues a parameterised SQL query (`WHERE record_date BETWEEN :from AND :to`). When both are absent the full list is returned.

**Rationale**: Loading the full record set in-memory and filtering with Kotlin is wasteful for large histories and violates the ticket requirement to filter "in the query."

**Alternatives considered**: In-memory Flux filtering — rejected per ticket technical notes.

---

### 4. Role enforcement via `@Secured` annotation on the controller

**Decision**: Annotate the new controller or its methods with `@Secured("VET", "ADMIN")` (Micronaut Security annotation), reading roles from the JWT claims.

**Rationale**: Consistent with the existing `isAuthenticated()` global rule and Micronaut Security's annotation-based model. No need for a separate security config file.

**Alternatives considered**: Adding additional `intercept-url-map` entries in `application.yml` — rejected because annotation-based rules are co-located with the code they protect and are easier to audit.

---

### 5. New controller (`PetMedicalRecordController`) rather than extending `PetController`

**Decision**: Create a dedicated `PetMedicalRecordController` at `@Controller("/api/pets/{petId}/medical-records")`.

**Rationale**: `PetController` is already responsible for CRUD on the pet aggregate. A separate controller keeps single-responsibility, makes security annotations explicit, and avoids bloating the existing controller.

---

### 6. `PetMedicalRecordType` modelled as a domain enum

**Decision**: Define a `PetMedicalRecordType` enum (`VACCINATION`, `DIAGNOSIS`, `TREATMENT`) stored as a `VARCHAR` in the database, not as a foreign-key lookup table.

**Rationale**: The set of types is small and bounded; an enum gives compile-time safety. If the set needs to grow dynamically in future it can be migrated to a lookup table without breaking existing data.

---

### 7. Record ID generated in the domain (UUID)

**Decision**: `PetMedicalRecordId` is a value object wrapping a `UUID`, generated via `UUID.randomUUID()` in the domain factory method — identical to how `PetId` is handled.

## Risks / Trade-offs

- **DB trigger complexity** → The Flyway migration that adds the immutability trigger must be tested in CI against a real PostgreSQL container. Mitigation: add an integration test that asserts a direct SQL UPDATE is rejected with an exception.
- **R2DBC dynamic query with optional params** → Micronaut Data R2DBC has limited support for nullable query parameters in derived queries; may need a `@Query` annotation with conditional SQL. Mitigation: use explicit `@Query` with `COALESCE`/`IS NULL OR` guard clauses.
- **Enum deserialization at HTTP boundary** → An unknown `type` string sent by the client must map to a `400 Bad Request`, not a `500`. Mitigation: validate `type` against the enum before mapping, surfacing a descriptive error.
- **Date-range ordering validation** → Performed at the service/use-case boundary before the query is dispatched; returns a domain-level `IllegalArgumentException` which the global HTTP exception handler maps to `400`.

## Migration Plan

1. Flyway `V2__create-pet-medical-record.sql`:
   - Creates `pet_medical_records` table in the `pet-service` schema.
   - Adds foreign key to `pet(id)`.
   - Revokes `UPDATE`/`DELETE` permissions on the table.
   - Adds a trigger that raises an exception on any `UPDATE` or `DELETE` operation.
2. No data backfill required (new feature, no existing rows).
3. Rollback: `V2` can be reverted by dropping the table and trigger; no existing data is affected.

## Open Questions

- Should `PetMedicalRecordType` be extensible at runtime (admin-managed lookup table)? Deferred — enum covers the MVP scope.
- Should creating a medical record publish a Kafka domain event for downstream consumers? Out of scope for ARE-16.
