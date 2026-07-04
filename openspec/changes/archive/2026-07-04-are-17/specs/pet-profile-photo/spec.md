## ADDED Requirements

### Requirement: Upload or replace a pet profile photo
The system SHALL allow an administrator to upload or replace the profile photo of an existing pet by submitting a multipart/form-data request. The photo SHALL be stored via the `PetPhotoStorageOutputPort` and the resulting URL SHALL be persisted on the pet record. The operation SHALL be idempotent: uploading a new photo when one already exists MUST replace the previous one.

#### Scenario: Successful upload of a pet photo
- **WHEN** a `PUT /api/pets/{id}/photo` request is made with a valid image file and a valid auth token
- **THEN** the system stores the photo, persists the resulting URL on the pet, and returns `200 OK` with the updated `PetResponse` including the new `profile_photo_url`

#### Scenario: Upload replaces an existing photo
- **WHEN** a `PUT /api/pets/{id}/photo` request is made for a pet that already has a photo
- **THEN** the previous photo file is removed from storage, the new photo is stored, and the pet record is updated with the new URL

#### Scenario: Upload returns 404 when pet does not exist
- **WHEN** a `PUT /api/pets/{id}/photo` request is made for a non-existent pet ID
- **THEN** the system returns `404 Not Found`

#### Scenario: Upload returns 401 when no auth token is provided
- **WHEN** a `PUT /api/pets/{id}/photo` request is made without an `Authorization` header
- **THEN** the system returns `401 Unauthorized`

### Requirement: Remove a pet profile photo
The system SHALL allow an administrator to remove the profile photo of a pet. After removal the pet's `profile_photo_url` SHALL be set to null in the database and the stored file SHALL be deleted from storage. The operation SHALL be idempotent: removing a photo from a pet with no photo MUST still return success.

#### Scenario: Successful removal of a pet photo
- **WHEN** a `DELETE /api/pets/{id}/photo` request is made for a pet that has a photo set and a valid auth token
- **THEN** the system deletes the stored file, sets `profile_photo_url` to null on the pet, and returns `204 No Content`

#### Scenario: Remove is idempotent when pet has no photo
- **WHEN** a `DELETE /api/pets/{id}/photo` request is made for a pet with no photo set
- **THEN** the system returns `204 No Content` without error

#### Scenario: Remove returns 404 when pet does not exist
- **WHEN** a `DELETE /api/pets/{id}/photo` request is made for a non-existent pet ID
- **THEN** the system returns `404 Not Found`

#### Scenario: Remove returns 401 when no auth token is provided
- **WHEN** a `DELETE /api/pets/{id}/photo` request is made without an `Authorization` header
- **THEN** the system returns `401 Unauthorized`

### Requirement: Photo cleanup on pet deletion
The system SHALL attempt to remove the stored photo file when a pet is deleted. This cleanup SHALL be best-effort: a failure to remove the file MUST NOT prevent the pet from being deleted.

#### Scenario: Photo is cleaned up when pet is deleted
- **WHEN** a `DELETE /api/pets/{id}` request is made for a pet that has a photo set
- **THEN** the system deletes the pet record, attempts to remove the photo from storage, and returns `204 No Content`
