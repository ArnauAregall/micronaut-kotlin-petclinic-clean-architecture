## ADDED Requirements

### Requirement: Address value object in ContactDetails domain model
The system SHALL model an address as an optional `Address` value object within `ContactDetails`, containing: street, city, state, postalCode, and country. All fields of `Address` MUST be non-blank when an address is present.

#### Scenario: ContactDetails created without address
- **WHEN** a `ContactDetails` is constructed with only email and phoneNumber (address is null)
- **THEN** the domain model is valid and `address` is null

#### Scenario: ContactDetails created with a valid address
- **WHEN** a `ContactDetails` is constructed with email, phoneNumber, and an `Address` with all fields non-blank
- **THEN** the domain model is valid and `address` contains the provided values

#### Scenario: Address with blank field rejected
- **WHEN** an `Address` is constructed with any blank field (e.g., empty street)
- **THEN** the construction SHALL fail with an `IllegalArgumentException`

### Requirement: Persist address in contact_details table
The system SHALL store address fields as nullable columns (`street`, `city`, `state`, `postal_code`, `country`) in the existing `contact_details` table. A Flyway migration SHALL add these columns.

#### Scenario: Address columns added by migration
- **WHEN** the Flyway migration V6 runs
- **THEN** the `contact_details` table has nullable `street`, `city`, `state`, `postal_code`, and `country` VARCHAR columns

#### Scenario: Existing rows unaffected
- **WHEN** the migration runs on a database with existing contact_details rows
- **THEN** all existing rows remain valid with NULL address columns

### Requirement: Update contact details with address via API
The system SHALL accept an optional `address` JSON object in the `PATCH /api/identities/{id}/contact-details` request body. When provided, all address fields (street, city, state, postal_code, country) MUST be non-blank.

#### Scenario: Set address on contact details
- **WHEN** a PATCH request includes `email`, `phone_number`, and a valid `address` object
- **THEN** the system responds with 204 No Content and persists the address

#### Scenario: Update contact details without address (clear address)
- **WHEN** a PATCH request includes `email` and `phone_number` but no `address` field (or `address` is null)
- **THEN** the system responds with 204 No Content and the stored address is cleared (set to null)

#### Scenario: Address object with blank fields rejected
- **WHEN** a PATCH request includes an `address` object with any blank field
- **THEN** the system responds with 400 Bad Request

#### Scenario: Unauthorized request rejected
- **WHEN** a PATCH request is sent without a valid Authorization header
- **THEN** the system responds with 401 Unauthorized

### Requirement: Load identity returns address in contact details
The system SHALL include the address (when present) in the contact details section of the `GET /api/identities/{id}` response.

#### Scenario: Identity with address in contact details
- **WHEN** a GET request is made for an identity that has contact details with an address
- **THEN** the response includes the `address` object with all five fields within `contact_details`

#### Scenario: Identity with contact details but no address
- **WHEN** a GET request is made for an identity that has contact details without an address
- **THEN** the response includes `contact_details` with `address` as null
