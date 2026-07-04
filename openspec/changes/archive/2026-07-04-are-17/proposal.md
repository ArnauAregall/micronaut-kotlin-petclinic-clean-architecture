## Why

Pets in the system are currently represented only by name, type, and birth date — there is no visual identity. Adding a profile photo makes the clinic experience more personal and helps staff and owners quickly recognise pets.

## What Changes

- Add a nullable `profile_photo_url` field to the `Pet` domain model and the `pet` database table.
- Expose REST endpoints on the pet-service to upload/replace (`PUT /api/pets/{id}/photo`) and remove (`DELETE /api/pets/{id}/photo`) a pet's profile photo.
- When fetching pet details (`GET /api/pets/{id}` and `GET /api/pets`), include `profile_photo_url` in the response; return a default placeholder URL when no photo has been set.
- Store photo files using a dedicated output port so the storage mechanism (local filesystem for now) is swappable without touching business logic.

## Capabilities

### New Capabilities

- `pet-profile-photo`: Upload, replace, and remove a profile photo for a pet. Includes storage output port, use case, HTTP endpoints, DB migration, and default-placeholder fallback in API responses.

### Modified Capabilities

- `pet-details`: The `GET /api/pets/{id}` and `GET /api/pets` responses now include a `profile_photo_url` field (string or null).

## Impact

- **pet-service domain model** — `Pet` data class gains a nullable `profilePhotoUrl: String?` field.
- **pet-service persistence** — `PetPersistenceEntity` gains `profile_photo_url VARCHAR(500)` column; Flyway migration `V2__add-pet-profile-photo.sql` is required.
- **pet-service HTTP layer** — `PetResponse` gains `profile_photo_url` field; `PetController` gains two new endpoints; `PetHttpMapper` updated.
- **pet-service application layer** — two new input ports (`SetPetProfilePhotoInputPort`, `RemovePetProfilePhotoInputPort`) and a new output port (`PetPhotoStorageOutputPort`); two new use cases.
- **pet-service infrastructure** — a local-filesystem implementation of `PetPhotoStorageOutputPort`; Micronaut multipart file upload config required.
- **No changes** to identity-service, vet-service, Kafka topics, or security configuration.
