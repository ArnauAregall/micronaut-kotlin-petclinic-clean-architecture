## ADDED Requirements

### Requirement: Address value object in ContactDetails
The system SHALL support an optional `Address` value object as part of `ContactDetails`. When an address is provided, it MUST contain at least `city` and `country` as non-blank values. The fields `streetLine1`, `streetLine2`, `stateProvince`, and `postalCode` are optional.

#### Scenario: ContactDetails without address remains valid
- **WHEN** an identity's contact details are updated with only `email` and `phoneNumber` (no `address` field)
- **THEN** the system SHALL accept the request and store contact details with a null address

#### Scenario: ContactDetails with a complete address
- **WHEN** an identity's contact details are updated with `email`, `phoneNumber`, and an `address` object containing `streetLine1`, `city`, `country`
- **THEN** the system SHALL store the address alongside the contact details

#### Scenario: Address requires city and country
- **WHEN** an address object is provided with a blank `city` or blank `country`
- **THEN** the system SHALL reject the request with a validation error

### Requirement: Add address via PATCH endpoint
The system SHALL allow administrators to add an address to an identity's contact details by including an `address` object in the `PATCH /api/identities/{id}/contact-details` request body.

#### Scenario: Add address to identity without existing address
- **WHEN** an authenticated administrator sends a PATCH request with a valid `address` object for an identity that has contact details but no address
- **THEN** the system SHALL persist the address and return HTTP 204

#### Scenario: Unauthorized request is rejected
- **WHEN** a request is sent without a valid Authorization header
- **THEN** the system SHALL return HTTP 401 Unauthorized

### Requirement: Update address via PATCH endpoint
The system SHALL allow administrators to update an existing address by sending a new `address` object in the `PATCH /api/identities/{id}/contact-details` request body. The entire address is replaced.

#### Scenario: Update existing address
- **WHEN** an authenticated administrator sends a PATCH request with a new `address` object for an identity that already has an address
- **THEN** the system SHALL replace the stored address with the new values and return HTTP 204

### Requirement: Remove address via PATCH endpoint
The system SHALL allow administrators to remove an address by sending `address: null` in the `PATCH /api/identities/{id}/contact-details` request body.

#### Scenario: Clear existing address
- **WHEN** an authenticated administrator sends a PATCH request with `address` set to `null` for an identity that has an address
- **THEN** the system SHALL clear all address columns and return HTTP 204

#### Scenario: Clear address when none exists
- **WHEN** an authenticated administrator sends a PATCH request with `address` set to `null` for an identity that has no address
- **THEN** the system SHALL accept the request (no-op) and return HTTP 204

### Requirement: Address included in identity response
The system SHALL include the address (when present) in the identity response returned by `GET /api/identities/{id}`.

#### Scenario: Identity with address returns address in response
- **WHEN** a GET request is made for an identity that has contact details with an address
- **THEN** the response SHALL include the `address` object nested within `contact_details`

#### Scenario: Identity without address returns null address
- **WHEN** a GET request is made for an identity that has contact details but no address
- **THEN** the response SHALL include `contact_details` with `address` as `null`
