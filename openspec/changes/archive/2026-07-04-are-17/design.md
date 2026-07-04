## Context

The pet-service is a reactive microservice (Micronaut 4 + R2DBC + Project Reactor) following hexagonal clean architecture. Currently, pets carry no visual identifier; the domain model, persistence entity, and API response all lack any photo field. This change introduces a nullable `profilePhotoUrl` on the `Pet` domain model, a corresponding column in the `pet` table, a new output port for photo storage, two new use cases (set/remove), two new HTTP endpoints, and updates the API response to include the field (with a default placeholder when unset).

## Goals / Non-Goals

**Goals:**
- Add `profile_photo_url` (nullable `String`) to the `Pet` domain model and the `pet` persistence table.
- Expose `PUT /api/pets/{id}/photo` to upload or replace a pet's profile photo (multipart/form-data).
- Expose `DELETE /api/pets/{id}/photo` to remove a pet's profile photo.
- Return `profile_photo_url` in `PetResponse`; fall back to a static default placeholder URL when the field is null.
- Abstract photo storage behind a `PetPhotoStorageOutputPort` so the storage backend is replaceable without touching business logic.

**Non-Goals:**
- Image resizing, format validation, or content moderation.
- Object storage (S3/MinIO/GCS) integration — local filesystem is the initial implementation.
- Serving stored photo files through the pet-service (file serving is the responsibility of the storage backend; the service stores and returns a URL).
- Changes to identity-service, vet-service, or Kafka topics.

## Decisions

### Decision 1 — Store a URL reference, not a binary blob

**Choice:** Persist a `VARCHAR(500)` URL in the `pet` table pointing to where the photo is accessible.

**Rationale:** Storing blobs in a relational DB couples storage to the DB, hurts query performance, and complicates migrations. A URL reference keeps the domain model storage-agnostic and makes it trivial to swap the backend (local → S3) later.

**Alternatives considered:**
- *Binary blob column* — rejected: bloats the DB, no CDN benefits, forces full-table scans when listing pets.
- *Separate `pet_photo` table* — rejected: one-to-one relationship with no additional metadata needed; a nullable column is simpler.

### Decision 2 — `PetPhotoStorageOutputPort` as the abstraction boundary

**Choice:** Introduce a new output port interface `PetPhotoStorageOutputPort` with `store(petId, bytes, contentType): Mono<String>` and `remove(petId): Mono<Unit>` returning/deleting the URL.

**Rationale:** Keeps use cases free of filesystem or SDK dependencies. The initial adapter writes to a configurable local directory; a future adapter can hit S3 with zero changes to domain or application layers.

### Decision 3 — Default placeholder URL in `PetResponse`, not in the domain model

**Choice:** The default placeholder (`/api/pets/photos/default`) is applied in `PetHttpMapper` when `profilePhotoUrl` is null.

**Rationale:** The domain model accurately represents the stored state (null = no photo). The placeholder is a presentation concern and belongs in the HTTP adapter layer, consistent with how `PetOwnerDTO` is assembled in the mapper today.

### Decision 4 — `PUT` for upload/replace, `DELETE` for remove

**Choice:** `PUT /api/pets/{id}/photo` (idempotent upload/replace) and `DELETE /api/pets/{id}/photo` (clear).

**Rationale:** `PUT` is the correct HTTP verb for idempotent resource creation/replacement at a known sub-resource URI. `PATCH` would imply a partial update of the parent resource, which is semantically wrong here.

### Decision 5 — Multipart file upload via Micronaut `CompletedFileUpload`

**Choice:** Use `@Part` with `CompletedFileUpload` in the controller, enabled by `micronaut.server.multipart.enabled: true` in `application.yml`.

**Rationale:** Micronaut's built-in multipart support integrates cleanly with reactive pipelines and avoids pulling in third-party upload libraries.

## Risks / Trade-offs

- **Local filesystem is not HA** — files are node-local; if the pet-service is horizontally scaled, photos stored on one node are inaccessible from others. Mitigation: the `PetPhotoStorageOutputPort` abstraction makes a shared-storage or S3 swap straightforward; document the limitation clearly in code comments.
- **No file type/size enforcement** — an attacker could upload arbitrarily large or malformed files. Mitigation: enforce a max upload size via `micronaut.server.multipart.max-file-size` config; content-type header validation is added in the use case.
- **Stale files on pet deletion** — removing a pet via `DELETE /api/pets/{id}` does not currently clean up the stored photo. Mitigation: invoke `PetPhotoStorageOutputPort.remove()` inside `DeletePetUseCase` as a best-effort side-effect (non-blocking, log on error).

## Migration Plan

1. Add Flyway migration `V2__add-pet-profile-photo.sql` — `ALTER TABLE pet ADD COLUMN profile_photo_url VARCHAR(500)`.
2. Deploy pet-service with the new column and code; existing pets receive `null` / default placeholder in responses — no data backfill required.
3. Rollback: drop the column (data loss limited to stored URLs, not files); file cleanup on rollback is manual.

## Open Questions

- Should the local storage path be a Micronaut `@Value`-injected config key (e.g. `petclinic.pets.photo.storage-dir`) or default to the system temp directory? — Recommend config key with a sensible default.
- Should the `DELETE /api/pets/{id}/photo` return `204 No Content` even if the pet has no photo set? — Recommend yes (idempotent, consistent with `DELETE /api/pets/{id}`).
