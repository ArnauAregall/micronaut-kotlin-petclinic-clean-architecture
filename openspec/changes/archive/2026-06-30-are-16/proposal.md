## Why

Vets have no way to record or review a pet's health history before a visit, making every appointment feel like meeting a stranger. Adding an append-only medical records capability preserves audit integrity while giving vets and admins the context they need.

## What Changes

- Introduce a `PetMedicalRecord` domain entity with fields: `date`, `type`, and `notes`.
- Expose a REST endpoint to add a medical record to a pet (`POST /api/vets/{vetId}/pets/{petId}/medical-records`).
- Expose a REST endpoint to query a pet's medical records in reverse chronological order with optional `from`/`to` date-range filtering (`GET /api/vets/{vetId}/pets/{petId}/medical-records`).
- Reject all edit and delete operations on medical records at the API, service, and repository layers (405 / 403).
- Enforce that only `VET` and `ADMIN` roles can create or read medical records (401 / 403 for others).
- Apply field-level validation (`date`, `type`, `notes` are required); validate that `from` ≤ `to` when a date range is supplied.
- Add database migration creating an immutable `pet_medical_records` table; apply DB-level constraints to prevent UPDATE/DELETE.

## Capabilities

### New Capabilities

- `pet-medical-records`: Append-only medical records per pet — create, query (reverse-chrono, date-range filter), immutability enforcement, and role-based access control.

### Modified Capabilities

## Impact

- New persistence table `pet_medical_records` (Flyway migration).
- New domain, application, and infrastructure classes inside the existing clean-architecture module boundaries.
- New HTTP controllers and DTOs under the REST adapter.
- Role-based security configuration extended to cover new endpoints.
- No changes to existing pet, owner, or vet endpoints.
