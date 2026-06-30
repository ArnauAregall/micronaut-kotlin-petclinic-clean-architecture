## ADDED Requirements

### Requirement: Authorised users can create a medical record for a pet
Only users with the `VET` or `ADMIN` role SHALL be permitted to create a medical record. Unauthenticated requests or requests from other roles MUST be rejected before any record is persisted.

#### Scenario: Vet creates a vaccination record
- **WHEN** a user with the `VET` role sends `POST /api/pets/{petId}/medical-records` with a valid `date`, `type` (`VACCINATION`), and `notes`
- **THEN** the system returns `201 Created` and the response body contains the persisted record with `id`, `date`, `type`, and `notes`

#### Scenario: Admin creates a diagnosis record
- **WHEN** a user with the `ADMIN` role sends `POST /api/pets/{petId}/medical-records` with a valid `date`, `type` (`DIAGNOSIS`), and `notes`
- **THEN** the system returns `201 Created` and the response body contains the persisted record

#### Scenario: Unauthenticated request is rejected
- **WHEN** an unauthenticated request is sent to `POST /api/pets/{petId}/medical-records`
- **THEN** the system returns `401 Unauthorized` and no record is created

#### Scenario: Unauthorised role is rejected
- **WHEN** a user without the `VET` or `ADMIN` role sends `POST /api/pets/{petId}/medical-records`
- **THEN** the system returns `403 Forbidden` and no record is created

---

### Requirement: Medical record fields are required and validated
The `date`, `type`, and `notes` fields of a medical record are all mandatory. The system SHALL return a structured `400 Bad Request` with field-level error messages when any required field is absent or blank.

#### Scenario: Missing date field
- **WHEN** a `VET` submits a create request with the `date` field absent
- **THEN** the system returns `400 Bad Request` with a validation error indicating `date` is required

#### Scenario: Missing type field
- **WHEN** a `VET` submits a create request with the `type` field absent
- **THEN** the system returns `400 Bad Request` with a validation error indicating `type` is required

#### Scenario: Missing notes field
- **WHEN** a `VET` submits a create request with the `notes` field blank or absent
- **THEN** the system returns `400 Bad Request` with a validation error indicating `notes` is required

#### Scenario: Invalid type value
- **WHEN** a `VET` submits a create request with an unrecognised `type` value
- **THEN** the system returns `400 Bad Request` with a descriptive error message

---

### Requirement: Medical records are immutable once saved
A medical record SHALL NOT be modifiable or deletable after creation. Any attempt to edit or delete a record MUST be rejected at the HTTP layer, and the database layer SHALL enforce immutability independently as a second line of defence.

#### Scenario: HTTP PUT is rejected
- **WHEN** any authenticated user sends `PUT /api/pets/{petId}/medical-records/{recordId}`
- **THEN** the system returns `405 Method Not Allowed`

#### Scenario: HTTP PATCH is rejected
- **WHEN** any authenticated user sends `PATCH /api/pets/{petId}/medical-records/{recordId}`
- **THEN** the system returns `405 Method Not Allowed`

#### Scenario: HTTP DELETE is rejected
- **WHEN** any authenticated user sends `DELETE /api/pets/{petId}/medical-records/{recordId}`
- **THEN** the system returns `405 Method Not Allowed`

#### Scenario: Direct database UPDATE is rejected
- **WHEN** a direct SQL `UPDATE` statement targets a row in `pet_medical_records`
- **THEN** the database raises an exception and the row is not modified

---

### Requirement: Authorised users can query a pet's medical records in reverse chronological order
Users with the `VET` or `ADMIN` role SHALL be able to retrieve all medical records for a given pet. Records MUST be returned sorted by `date` descending (most recent first).

#### Scenario: Vet queries all records for a pet
- **WHEN** a `VET` sends `GET /api/pets/{petId}/medical-records`
- **THEN** the system returns `200 OK` with a list of all medical records for that pet sorted by `date` descending

#### Scenario: Admin queries all records for a pet
- **WHEN** an `ADMIN` sends `GET /api/pets/{petId}/medical-records`
- **THEN** the system returns `200 OK` with all records sorted newest first

#### Scenario: No records exist for the pet
- **WHEN** a `VET` queries medical records for a pet that has none
- **THEN** the system returns `200 OK` with an empty list

#### Scenario: Unauthenticated query is rejected
- **WHEN** an unauthenticated request is sent to `GET /api/pets/{petId}/medical-records`
- **THEN** the system returns `401 Unauthorized`

---

### Requirement: Medical records can be filtered by an inclusive date range
The query endpoint SHALL accept optional `from` and `to` query parameters (`YYYY-MM-DD`). When supplied, only records whose `date` falls within the inclusive range SHALL be returned. Filtering MUST be applied in the database query.

#### Scenario: Records within range are returned
- **WHEN** a `VET` sends `GET /api/pets/{petId}/medical-records?from=2024-01-01&to=2024-06-30`
- **THEN** the system returns `200 OK` with only records whose `date` is between `2024-01-01` and `2024-06-30` inclusive

#### Scenario: No records match the date range
- **WHEN** a `VET` queries with a date range that matches no records
- **THEN** the system returns `200 OK` with an empty list

#### Scenario: Only `from` is supplied
- **WHEN** a `VET` sends `GET /api/pets/{petId}/medical-records?from=2024-01-01`
- **THEN** the system returns `200 OK` with all records on or after `2024-01-01`

#### Scenario: Only `to` is supplied
- **WHEN** a `VET` sends `GET /api/pets/{petId}/medical-records?to=2024-06-30`
- **THEN** the system returns `200 OK` with all records on or before `2024-06-30`

---

### Requirement: Date range parameters must be logically ordered
When both `from` and `to` are provided, `from` MUST be less than or equal to `to`. If `from` is later than `to` the system SHALL return a `400 Bad Request` with a descriptive validation error and return no records.

#### Scenario: from is later than to
- **WHEN** a `VET` sends `GET /api/pets/{petId}/medical-records?from=2024-06-30&to=2024-01-01`
- **THEN** the system returns `400 Bad Request` with an error message stating the `from` date must not be after the `to` date
