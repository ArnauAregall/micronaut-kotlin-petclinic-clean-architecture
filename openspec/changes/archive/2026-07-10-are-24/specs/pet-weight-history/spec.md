## ADDED Requirements

### Requirement: Log a weight measurement for a pet
The system SHALL allow an authenticated user to record a weight measurement in kilograms (kg) with a measurement date for a given pet. Each measurement is stored as an independent entry, building a history over time.

#### Scenario: Successfully log a weight measurement
- **WHEN** an authenticated user sends `POST /api/pets/{id}/weights` with a valid `weight_kg` (positive number) and `measured_on` (non-future date)
- **THEN** the system SHALL return HTTP 201 with the persisted measurement including its generated `id`, `weight_kg`, and `measured_on`

#### Scenario: Log weight for a non-existent pet
- **WHEN** an authenticated user sends `POST /api/pets/{id}/weights` with a pet `id` that does not exist
- **THEN** the system SHALL return HTTP 404

#### Scenario: Log weight with a negative or zero kg value
- **WHEN** an authenticated user sends `POST /api/pets/{id}/weights` with `weight_kg` ≤ 0
- **THEN** the system SHALL return HTTP 400

#### Scenario: Log weight with a future measured_on date
- **WHEN** an authenticated user sends `POST /api/pets/{id}/weights` with `measured_on` set to a future date
- **THEN** the system SHALL return HTTP 400

#### Scenario: Unauthenticated user attempts to log a weight
- **WHEN** a request to `POST /api/pets/{id}/weights` is made without a valid authentication token
- **THEN** the system SHALL return HTTP 401

### Requirement: Retrieve weight history for a pet
The system SHALL allow an authenticated user to retrieve all weight measurements for a given pet, ordered chronologically by measurement date ascending (oldest first).

#### Scenario: Retrieve weight history for a pet with measurements
- **WHEN** an authenticated user sends `GET /api/pets/{id}/weights` for a pet that has one or more weight measurements
- **THEN** the system SHALL return HTTP 200 with an array of measurements ordered by `measured_on` ascending, each containing `id`, `weight_kg`, and `measured_on`

#### Scenario: Retrieve weight history for a pet with no measurements
- **WHEN** an authenticated user sends `GET /api/pets/{id}/weights` for a pet that has no weight measurements
- **THEN** the system SHALL return HTTP 200 with an empty array

#### Scenario: Retrieve weight history for a non-existent pet
- **WHEN** an authenticated user sends `GET /api/pets/{id}/weights` with a pet `id` that does not exist
- **THEN** the system SHALL return HTTP 404

#### Scenario: Unauthenticated user attempts to retrieve weight history
- **WHEN** a request to `GET /api/pets/{id}/weights` is made without a valid authentication token
- **THEN** the system SHALL return HTTP 401

### Requirement: Most recent weight surfaced on pet profile
When loading a pet's profile, the system SHALL include the most recent weight measurement (by `measured_on` date) in the response, if any measurements exist.

#### Scenario: Pet profile includes latest weight when measurements exist
- **WHEN** an authenticated user sends `GET /api/pets/{id}` for a pet that has one or more weight measurements
- **THEN** the response SHALL include a `latest_weight` object with the `weight_kg` and `measured_on` of the most recently dated measurement

#### Scenario: Pet profile omits latest_weight when no measurements exist
- **WHEN** an authenticated user sends `GET /api/pets/{id}` for a pet that has no weight measurements
- **THEN** the response SHALL omit `latest_weight` (or return it as `null`)

### Requirement: Weight measurement cascade-deleted with pet
When a pet is deleted, all associated weight measurements SHALL be removed automatically.

#### Scenario: Pet deletion removes all weight measurements
- **WHEN** an authenticated user deletes a pet via `DELETE /api/pets/{id}`
- **THEN** all `pet_weight_measurement` rows for that pet SHALL be removed from the database
