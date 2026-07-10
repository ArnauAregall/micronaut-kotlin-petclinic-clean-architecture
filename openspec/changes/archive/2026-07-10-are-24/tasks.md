## 1. Database Migration

- [x] 1.1 Create `V2__create-pet-weight-measurement.sql` in `pet-service/src/main/resources/db/migrations/` with the `pet_weight_measurement` table (`id`, `pet_id` FK → `pet(id)` ON DELETE CASCADE, `weight_kg NUMERIC(5,2)`, `measured_on DATE`)

## 2. Domain Model

- [x] 2.1 Create `PetWeightMeasurementId` value class (UUID-backed) in `pet-service` domain model package
- [x] 2.2 Create `PetWeightMeasurement` data class with fields `id: PetWeightMeasurementId`, `petId: PetId`, `weightInKg: BigDecimal`, `measuredOn: LocalDate` and init validation (weightInKg > 0, measuredOn not future)

## 3. Application Ports

- [x] 3.1 Create `LogPetWeightCommand` data class and `LogPetWeightInputPort` interface with `logPetWeight(command): UnitReactive`
- [x] 3.2 Create `GetPetWeightHistoryCommand` data class and `GetPetWeightHistoryInputPort` interface with `getPetWeightHistory(command): CollectionReactive<PetWeightMeasurement>`
- [x] 3.3 Create `PetWeightMeasurementOutputPort` interface with `savePetWeightMeasurement(measurement): UnitReactive` and `findPetWeightMeasurementsByPetId(petId): CollectionReactive<PetWeightMeasurement>`

## 4. Application Use Cases

- [x] 4.1 Implement `LogPetWeightUseCase`: validate pet exists (via `PetOutputPort`), create `PetWeightMeasurement`, persist via `PetWeightMeasurementOutputPort`
- [x] 4.2 Implement `GetPetWeightHistoryUseCase`: validate pet exists (via `PetOutputPort`), retrieve measurements ordered by `measuredOn` ascending via `PetWeightMeasurementOutputPort`
- [x] 4.3 Write unit tests for `LogPetWeightUseCase` (success, pet not found, invalid weight, future date)
- [x] 4.4 Write unit tests for `GetPetWeightHistoryUseCase` (success with results, success with empty, pet not found)

## 5. Persistence Adapter

- [x] 5.1 Create `PetWeightMeasurementPersistenceEntity` (`@MappedEntity("pet_weight_measurement")`) with `id`, `petId`, `weightKg`, `measuredOn`
- [x] 5.2 Create `PetWeightMeasurementR2dbcRepository` (Micronaut Data reactive repository) with `findByPetIdOrderByMeasuredOnAsc`
- [x] 5.3 Create `PetWeightMeasurementPersistenceMapper` to map between domain model and persistence entity
- [x] 5.4 Implement `PetWeightMeasurementPersistenceAdapter` implementing `PetWeightMeasurementOutputPort`
- [x] 5.5 Write integration test `PetWeightMeasurementPersistenceAdapterIT` covering save and findByPetId

## 6. HTTP Input Adapter

- [x] 6.1 Create `LogPetWeightRequest` DTO (`weight_kg: BigDecimal`, `measured_on: LocalDate`) with `@NotNull` / `@Positive` / `@PastOrPresent` validation annotations
- [x] 6.2 Create `PetWeightMeasurementResponse` DTO (`id`, `weight_kg`, `measured_on`)
- [x] 6.3 Create `LatestWeightDTO` (`weight_kg`, `measured_on`) and add optional `latest_weight: LatestWeightDTO?` field to `PetResponse`
- [x] 6.4 Create `PetWeightController` at `/api/pets/{id}/weights` with `POST` (log weight → 201) and `GET` (history → 200) endpoints
- [x] 6.5 Update `PetHttpMapper` (or create `PetWeightHttpMapper`) to map use case results to/from HTTP DTOs
- [x] 6.6 Update `PetController.loadPet` to enrich `PetResponse.latestWeight` by calling `GetPetWeightHistoryInputPort` and taking the last (most recent) element
- [x] 6.7 Write integration test `PetWeightControllerIT` covering: log weight (201), log weight pet not found (404), log weight invalid body (400), get history (200 with data), get history empty (200 empty array), get history pet not found (404), unauthenticated (401)
