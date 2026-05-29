## ADDED Requirements

### Requirement: Address value object on Contact Details
The system SHALL support an optional `Address` on `ContactDetails` consisting of five fields: street, city, state, postalCode, and country. When an address is present, all five fields MUST be non-blank.

#### Scenario: ContactDetails created without address
- **WHEN** an administrator updates contact details providing only email and phoneNumber (no address)
- **THEN** the system stores the contact details with a null address

#### Scenario: ContactDetails created with valid address
- **WHEN** an administrator updates contact details providing email, phoneNumber, and a complete address (all five fields non-blank)
- **THEN** the system stores the contact details including the address

#### Scenario: Address with missing fields is rejected
- **WHEN** an administrator provides an address object with one or more blank or missing fields
- **THEN** the system rejects the request with a 400 Bad Request error

### Requirement: Add address via PATCH endpoint
The system SHALL accept an optional `address` object in the `PATCH /api/identities/{id}/contact-details` request body with fields: `street`, `city`, `state`, `postal_code`, `country`.

#### Scenario: Add address to identity without existing address
- **WHEN** an administrator sends a PATCH request with email, phoneNumber, and a valid address object
- **THEN** the system responds with 204 No Content and persists the address

#### Scenario: Update existing address
- **WHEN** an administrator sends a PATCH request with a different address for an identity that already has one
- **THEN** the system responds with 204 No Content and the stored address is replaced with the new values

### Requirement: Remove address via PATCH endpoint
The system SHALL allow removing an address by sending `null` for the address field or omitting it entirely while providing email and phoneNumber.

#### Scenario: Remove address by sending null
- **WHEN** an administrator sends a PATCH request with email, phoneNumber, and `"address": null`
- **THEN** the system responds with 204 No Content and the stored address is cleared

#### Scenario: Remove address by omitting the field
- **WHEN** an administrator sends a PATCH request with only email and phoneNumber (address field absent)
- **THEN** the system responds with 204 No Content and the stored address is cleared

### Requirement: Address included in GET identity response
The system SHALL include the address in the `contact_details` object of the `GET /api/identities/{id}` response when an address is present.

#### Scenario: Identity with address returns address in response
- **WHEN** a client requests an identity that has contact details with an address
- **THEN** the response includes `contact_details.address` with all five fields

#### Scenario: Identity without address returns null address
- **WHEN** a client requests an identity that has contact details without an address
- **THEN** the response includes `contact_details.address` as null

### Requirement: Database schema supports address columns
The system SHALL store address data as nullable columns on the `contact_details` table with a CHECK constraint ensuring all-or-nothing (either all five columns are non-null or all are null).

#### Scenario: Migration adds address columns
- **WHEN** the Flyway migration runs
- **THEN** the `contact_details` table has columns `street`, `city`, `state`, `postal_code`, `country` (all nullable VARCHAR) and a CHECK constraint enforcing all-or-nothing
