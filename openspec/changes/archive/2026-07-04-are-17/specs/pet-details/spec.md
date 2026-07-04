## ADDED Requirements

### Requirement: Pet response includes profile photo URL
The `GET /api/pets/{id}` and `GET /api/pets` responses SHALL include a `profile_photo_url` field. When a pet has no photo set, the field SHALL contain a default placeholder URL (`/api/pets/photos/default`) rather than null, so consumers always receive a displayable image reference.

#### Scenario: Pet with a photo returns its URL
- **WHEN** a `GET /api/pets/{id}` request is made for a pet that has a `profile_photo_url` set
- **THEN** the response body contains `profile_photo_url` equal to the stored URL

#### Scenario: Pet without a photo returns the default placeholder URL
- **WHEN** a `GET /api/pets/{id}` request is made for a pet with no photo set
- **THEN** the response body contains `profile_photo_url` equal to `/api/pets/photos/default`

#### Scenario: Pet list entries include profile photo URLs
- **WHEN** a `GET /api/pets` request is made
- **THEN** each pet entry in the response includes a `profile_photo_url` field, defaulting to `/api/pets/photos/default` when no photo is set
