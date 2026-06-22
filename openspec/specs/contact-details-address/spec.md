## Requirements

### Requirement: Contact Details support an optional worldwide address
The `ContactDetails` domain model SHALL support an optional `Address` capable of representing addresses worldwide. The address SHALL be composed of a street/address line, a city, an optional state-or-region, a postal code, and an ISO 3166-1 alpha-2 country code. Contact Details without an address SHALL remain valid (the address is optional).

#### Scenario: Contact Details created without an address
- **WHEN** Contact Details are created with only an email and phone number and no address
- **THEN** the Contact Details SHALL be valid and its address SHALL be absent

#### Scenario: Contact Details created with a complete address
- **WHEN** Contact Details are created with an address containing line, city, postal code, and country code
- **THEN** the Contact Details SHALL be valid and SHALL retain all address fields

### Requirement: Address field validation
An `Address`, when present, SHALL require a non-blank address line, a non-blank city, a non-blank postal code, and a non-blank ISO 3166-1 alpha-2 country code (two uppercase letters). The state-or-region SHALL be optional to accommodate countries that do not use it.

#### Scenario: Address missing a mandatory field is rejected
- **WHEN** an Address is constructed with a blank line, city, postal code, or country code
- **THEN** construction SHALL fail with a validation error naming the offending field

#### Scenario: Country code must be a valid ISO 3166-1 alpha-2 code
- **WHEN** an Address is constructed with a country code that is not two uppercase letters of a known ISO 3166-1 alpha-2 code
- **THEN** construction SHALL fail with a validation error about the country code

#### Scenario: State or region may be omitted
- **WHEN** an Address is constructed for a country without states and the state-or-region is omitted
- **THEN** construction SHALL succeed

### Requirement: Administrator can add an address to Contact Details
An administrator SHALL be able to add an address to the Contact Details of any Identity (including those backing Pet Owners and Vets) through the Contact Details update flow. Adding an address SHALL persist all address fields against the Identity's Contact Details.

#### Scenario: Add address to an Identity that has none
- **WHEN** an administrator updates an Identity's Contact Details including a valid address, and the Contact Details previously had no address
- **THEN** the address SHALL be stored and subsequently returned when the Identity's Contact Details are read

#### Scenario: Add address while creating Contact Details
- **WHEN** an administrator updates Contact Details with email, phone number, and address for an Identity that had no Contact Details
- **THEN** the Contact Details SHALL be created with the address persisted

### Requirement: Administrator can update an existing address
An administrator SHALL be able to change any field of an existing address through the Contact Details update flow. Updating SHALL replace the stored address fields with the provided values.

#### Scenario: Update fields of an existing address
- **WHEN** an administrator updates the Contact Details of an Identity that already has an address, providing a new address
- **THEN** the stored address SHALL reflect the new values and no duplicate Contact Details record SHALL be created

### Requirement: Administrator can remove an address
An administrator SHALL be able to remove the address from Contact Details while keeping the email and phone number. Removing the address SHALL be expressed by updating Contact Details without an address (omitted/null), and SHALL clear the persisted address fields.

#### Scenario: Remove the address of an Identity
- **WHEN** an administrator updates an Identity's Contact Details without an address, and the Contact Details previously had one
- **THEN** the stored address SHALL be cleared and reading the Contact Details SHALL return no address while email and phone number remain unchanged

### Requirement: Contact Details HTTP API exposes the address
The `PATCH /api/identities/{id}/contact-details` request body SHALL accept an optional nested `address` object, and the Identity response's `contact_details` block SHALL include the `address` object when present. The API SHALL remain backward compatible: requests and responses without an address SHALL continue to work.

#### Scenario: Update request includes an address
- **WHEN** a client sends a `PATCH /api/identities/{id}/contact-details` with email, phone number, and a valid nested `address`
- **THEN** the API SHALL respond `204 No Content` and a subsequent `GET /api/identities/{id}` SHALL include the `address` in `contact_details`

#### Scenario: Invalid address in request is rejected
- **WHEN** a client sends a `PATCH /api/identities/{id}/contact-details` with an address missing a mandatory field or with an invalid country code
- **THEN** the API SHALL respond with a `400 Bad Request` validation error

#### Scenario: Update request omits the address
- **WHEN** a client sends a `PATCH /api/identities/{id}/contact-details` with only email and phone number
- **THEN** the API SHALL respond `204 No Content` and the Contact Details SHALL have no address

#### Scenario: Response omits address when absent
- **WHEN** a client performs `GET /api/identities/{id}` for an Identity whose Contact Details have no address
- **THEN** the `contact_details` block SHALL be present without an `address` field (or with `address` null)
</content>
</invoke>
