## 1. Domain Model

- [x] 1.1 Add nullable `profilePhotoUrl: String?` field to the `Pet` data class in `pet-service/src/main/kotlin/tech/aaregall/lab/petclinic/pet/domain/model/Pet.kt`
- [x] 1.2 Update `PetTest` unit test to cover the new field (with and without a photo URL)

## 2. Application Ports

- [x] 2.1 Create `SetPetProfilePhotoInputPort` fun interface with `SetPetProfilePhotoCommand` (petId, photoBytes, contentType) in `application/ports/input/`
- [x] 2.2 Create `RemovePetProfilePhotoInputPort` fun interface with `RemovePetProfilePhotoCommand` (petId) in `application/ports/input/`
- [x] 2.3 Create `PetPhotoStorageOutputPort` interface with `store(petId: PetId, photoBytes: ByteArray, contentType: String): UnitReactive<String>` and `remove(petId: PetId): UnitReactive<Unit>` in `application/ports/output/`

## 3. Use Cases

- [x] 3.1 Implement `SetPetProfilePhotoUseCase` (`@UseCase internal class`) that loads the pet, delegates storage to `PetPhotoStorageOutputPort`, updates `pet.profilePhotoUrl`, and persists via `PetOutputPort.updatePet()`
- [x] 3.2 Implement `RemovePetProfilePhotoUseCase` (`@UseCase internal class`) that loads the pet, calls `PetPhotoStorageOutputPort.remove()`, sets `pet.profilePhotoUrl = null`, and persists via `PetOutputPort.updatePet()`
- [x] 3.3 Update `DeletePetUseCase` to call `PetPhotoStorageOutputPort.remove()` as a best-effort side-effect before/after deleting the pet (swallow errors, log only)
- [x] 3.4 Write `SetPetProfilePhotoUseCaseTest` unit test (MockK) covering happy path, pet not found, and storage failure
- [x] 3.5 Write `RemovePetProfilePhotoUseCaseTest` unit test (MockK) covering happy path, pet not found, and no-photo idempotent case

## 4. Persistence & Storage Infrastructure

- [x] 4.1 Add Flyway migration `V2__add-pet-profile-photo.sql` in `pet-service/src/main/resources/db/migrations/` with `ALTER TABLE pet ADD COLUMN profile_photo_url VARCHAR(500);`
- [x] 4.2 Add `profilePhotoUrl: String?` field to `PetPersistenceEntity` (`@MappedEntity("pet")`)
- [x] 4.3 Update `PetPersistenceMapper` to map `profilePhotoUrl` between `Pet` domain model and `PetPersistenceEntity`
- [x] 4.4 Update `PetPersistenceMapperTest` to cover the new field in both mapping directions
- [x] 4.5 Implement `LocalFilePetPhotoStorageAdapter` (`@Singleton`) implementing `PetPhotoStorageOutputPort`: writes bytes to a configurable directory (`petclinic.pets.photo.storage-dir`), returns a URL path `/api/pets/{petId}/photo`, and deletes the file on remove (no-op if file absent)
- [x] 4.6 Add `petclinic.pets.photo.storage-dir` config key to `pet-service/src/main/resources/application.yml` with a default value (e.g. `${java.io.tmpdir}/petclinic/photos`)

## 5. HTTP Layer

- [x] 5.1 Add `profilePhotoUrl: String` field to `PetResponse` with JSON property name `profile_photo_url`
- [x] 5.2 Update `PetHttpMapper.mapToResponse()` to populate `profilePhotoUrl`, falling back to `/api/pets/photos/default` when the domain field is null
- [x] 5.3 Add `PUT /{id}/photo` endpoint to `PetController` accepting `@Part photo: CompletedFileUpload`, invoking `SetPetProfilePhotoInputPort`, returning `200 OK` with `PetResponse`
- [x] 5.4 Add `DELETE /{id}/photo` endpoint to `PetController` invoking `RemovePetProfilePhotoInputPort`, returning `204 No Content`
- [x] 5.5 Add a `GET /photos/default` endpoint (or static resource route) to `PetController` that serves the default placeholder image bytes (can be a small bundled PNG in `src/main/resources/`)

## 6. Configuration

- [x] 6.1 Enable multipart uploads in `pet-service/src/main/resources/application.yml`: set `micronaut.server.multipart.enabled: true` and `micronaut.server.multipart.max-file-size` (e.g. `5MB`)

## 7. Integration Tests

- [x] 7.1 Update `PetControllerIT` to assert that `GET /api/pets/{id}` responses include `profile_photo_url` (default placeholder for new pets)
- [x] 7.2 Add integration test scenario in `PetControllerIT` for `PUT /{id}/photo` (happy path 200, 401 no token, 404 pet not found)
- [x] 7.3 Add integration test scenario in `PetControllerIT` for `DELETE /{id}/photo` (happy path 204, 401 no token, 404 pet not found, idempotent when no photo set)
- [x] 7.4 Update `PetPersistenceAdapterIT` to verify that `profilePhotoUrl` is persisted and retrieved correctly
