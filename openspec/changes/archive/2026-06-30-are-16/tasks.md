## 1. Domain Model

- [x] 1.1 Create `PetMedicalRecordId` value object (UUID wrapper with `create()` and `of()` factory methods) in `pet-service/.../domain/model/`
- [x] 1.2 Create `PetMedicalRecordType` enum (`VACCINATION`, `DIAGNOSIS`, `TREATMENT`) in `pet-service/.../domain/model/`
- [x] 1.3 Create `PetMedicalRecord` data class (`id`, `petId`, `date`, `type`, `notes`) in `pet-service/.../domain/model/`

## 2. Application Layer – Input Ports

- [x] 2.1 Create `CreatePetMedicalRecordInputPort` fun interface with `CreatePetMedicalRecordCommand` and `CreatePetMedicalRecordCommandException`
- [x] 2.2 Create `SearchPetMedicalRecordsInputPort` fun interface with `SearchPetMedicalRecordsCommand` (petId, optional `from`/`to` `LocalDate`)

## 3. Application Layer – Output Port

- [x] 3.1 Create `PetMedicalRecordOutputPort` interface with `savePetMedicalRecord(record: PetMedicalRecord)` and `findPetMedicalRecords(petId, from?, to?)` returning reactive types

## 4. Application Layer – Use Cases

- [x] 4.1 Create `CreatePetMedicalRecordUseCase` (`@UseCase`) implementing `CreatePetMedicalRecordInputPort`; validate pet exists before saving; throw `CreatePetMedicalRecordCommandException` for unknown pets
- [x] 4.2 Create `SearchPetMedicalRecordsUseCase` (`@UseCase`) implementing `SearchPetMedicalRecordsInputPort`; validate `from` ≤ `to` when both are present, throwing `IllegalArgumentException` on violation

## 5. Persistence – Infrastructure Adapter

- [x] 5.1 Create Flyway migration `V2__create-pet-medical-record.sql`: table `pet_medical_records` (id UUID PK, pet_id UUID FK → pet(id), record_date DATE NOT NULL, type VARCHAR NOT NULL, notes TEXT NOT NULL); revoke UPDATE/DELETE; add immutability trigger
- [x] 5.2 Create `PetMedicalRecordPersistenceEntity` (`@MappedEntity("pet_medical_records")`)
- [x] 5.3 Create `PetMedicalRecordR2dbcRepository` (`@R2dbcRepository`) with a `@Query`-annotated method supporting optional `from`/`to` date filtering ordered by `record_date DESC`
- [x] 5.4 Create `PetMedicalRecordPersistenceMapper` (domain ↔ entity conversion)
- [x] 5.5 Create `PetMedicalRecordPersistenceAdapter` (`@Singleton`) implementing `PetMedicalRecordOutputPort`

## 6. HTTP Adapter

- [x] 6.1 Create `CreatePetMedicalRecordRequest` DTO with `@NotNull date: LocalDate`, `@NotBlank type: String`, `@NotBlank notes: String`; add `@Serdeable`
- [x] 6.2 Create `PetMedicalRecordResponse` DTO (`id`, `date`, `type`, `notes`); add `@Serdeable`
- [x] 6.3 Create `PetMedicalRecordHttpMapper` (`@Singleton`) for request → command and domain → response conversions
- [x] 6.4 Create `PetMedicalRecordController` (`@Controller("/api/pets/{petId}/medical-records")`, `@Secured("VET", "ADMIN")`):
  - `POST /` → `201 Created` with body
  - `GET /` with optional `from`/`to` query params → `200 OK` with list

## 7. Immutability at HTTP Layer

- [x] 7.1 Confirm that `PUT`, `PATCH`, and `DELETE` methods on `PetMedicalRecordController` are not defined (Micronaut will return `405` automatically for unregistered methods on a registered controller path)

## 8. Error Handling

- [x] 8.1 Verify the existing `HttpExceptionHandler` / `CommonHttpExceptionHandler` maps `IllegalArgumentException` (date-range violation) to `400 Bad Request` with a structured body; add or adjust handling if needed

## 9. Tests

- [x] 9.1 Unit test `CreatePetMedicalRecordUseCase`: happy path, pet not found, command exception
- [x] 9.2 Unit test `SearchPetMedicalRecordsUseCase`: happy path, empty result, `from` > `to` validation error
- [x] 9.3 Integration test `PetMedicalRecordController` (Micronaut test + Testcontainers PostgreSQL):
  - `POST` creates record as VET and ADMIN (201)
  - `POST` rejected for unauthenticated / wrong role (401 / 403)
  - `POST` rejects missing/blank fields (400 with field errors)
  - `GET` returns records reverse-chrono
  - `GET` with date range returns correct subset
  - `GET` with `from` > `to` returns 400
  - `PUT` / `PATCH` / `DELETE` return 405
- [x] 9.4 Integration test: direct SQL UPDATE on `pet_medical_records` is rejected by the database trigger
