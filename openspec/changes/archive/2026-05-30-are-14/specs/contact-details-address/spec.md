## ADDED Requirements

### Requirement: Address value object in Contact Details
The system SHALL support an optional `Address` value object as part of `ContactDetails`. An `Address` MUST contain non-blank `street`, `city`, and `country` fields. `state` and `postalCode` fields SHALL be optional (nullable).

#### Scenario: Valid address with all fields
- **WHEN** an address is provided with street "123 Main St", city "Barcelona", state "Catalonia", postalCode "08001", country "Spain"
- **THEN** the system SHALL accept and store the address

#### Scenario: Valid address with only required fields
- **WHEN** an address is provided with street "10 Downing St", city "London", country "United Kingdom" and state and postalCode are null
- **THEN** the system SHALL accept and store the address

#### Scenario: Invalid address with blank required field
- **WHEN** an address is provided with an empty or blank street, city, or country
- **THEN** the system SHALL reject the request with a validation error

### Requirement: Add address to identity contact details
The system SHALL allow administrators to add an address when updating an identity's contact details via `PATCH /api/identities/{id}/contact-details`. The request body SHALL accept an optional `address` object alongside the existing `email` and `phone_number` fields.

#### Scenario: Update contact details with address
- **WHEN** an administrator sends a PATCH request with email, phone_number, and a valid address object
- **THEN** the system SHALL persist the address and return HTTP 204

#### Scenario: Update contact details without address field
- **WHEN** an administrator sends a PATCH request with email and phone_number but no address field
- **THEN** the system SHALL update email and phone_number and set the address to null, returning HTTP 204

### Requirement: Update existing address
The system SHALL allow administrators to replace an existing address by providing a new address object in the contact details update request.

#### Scenario: Replace existing address with new address
- **WHEN** an identity already has an address and an administrator sends a PATCH request with a different address object
- **THEN** the system SHALL replace the stored address with the new one and return HTTP 204

### Requirement: Remove address from identity contact details
The system SHALL allow administrators to remove an address by sending `"address": null` in the contact details update request.

#### Scenario: Remove address by sending null
- **WHEN** an identity has an existing address and an administrator sends a PATCH request with `"address": null`
- **THEN** the system SHALL remove the address (set all address columns to NULL) and return HTTP 204

### Requirement: Address included in identity response
The system SHALL include the address in the identity response when loading an identity that has contact details with an address.

#### Scenario: Load identity with address
- **WHEN** an administrator loads an identity that has contact details with an address
- **THEN** the response SHALL include the address object within the contact_details field

#### Scenario: Load identity without address
- **WHEN** an administrator loads an identity that has contact details without an address
- **THEN** the response SHALL include contact_details with a null address field
