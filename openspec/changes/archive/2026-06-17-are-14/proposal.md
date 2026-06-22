## Why

Contact Details in the Identity service currently store only an email and a phone number. The platform needs to keep a complete postal address (with worldwide coverage) for every person, so that administrators can manage where Pet Owners and Vets are located — for billing, correspondence, and on-site visits. (ARE-14)

## What Changes

- Extend the `ContactDetails` domain model in the identity-service to optionally carry a structured `Address` (street/line, city, state-or-region, postal code, and ISO country code) with worldwide coverage.
- Allow an administrator to **add**, **update**, and **remove** the address as part of the existing Contact Details update flow, for any Identity — including those backing Pet Owners and Vets.
- Persist the address fields alongside the existing `contact_details` table via a new, additive Flyway migration (no breaking change to existing rows; address is nullable).
- Extend the HTTP API (`PATCH /api/identities/{id}/contact-details` request body and the `contact_details` block of the Identity response) to accept and return the address. Omitting/nulling the address removes it.
- Add domain validation rules for address fields tailored to worldwide addresses (e.g. required line/city/country, ISO 3166-1 alpha-2 country code), keeping the partial/optional fields tolerant of international formats.
- Update unit and integration tests across domain, use case, persistence, and controller layers to cover adding, updating, and removing an address.

No change is required to the vet-service or pet-service: they already consume identity events and only react to role/deletion changes; addresses live with the Identity in the identity-service, which is the single source of truth for both Pet Owners and Vets.

## Capabilities

### New Capabilities
- `contact-details-address`: An optional, worldwide-capable postal address attached to an Identity's Contact Details, that an administrator can add, update, or remove through the Contact Details management flow for both Pet Owners and Vets.

### Modified Capabilities
<!-- No existing capability spec covers Contact Details; this introduces the first one for it. -->

## Impact

- **identity-service domain**: `ContactDetails` value object gains an optional `Address` value object; new `Address.kt` with validation.
- **identity-service application**: `UpdateIdentityContactDetailsCommand` and `UpdateIdentityContactDetailsInputPort` carry optional address data; use case constructs `ContactDetails` with the address. Output port signature unchanged.
- **identity-service infrastructure (persistence)**: `ContactDetailsJpaEntity`, `ContactDetailsPersistenceMapper`, and `ContactDetailsPersistenceAdapter` handle address columns (including clearing them on removal). New additive Flyway migration `V*__alter-contact-details-add-address.sql`.
- **identity-service infrastructure (HTTP)**: `UpdateIdentityContactDetailsRequest`, `ContactDetailsDTO` response, and `IdentityHttpMapper` gain a nested address object.
- **APIs**: `PATCH /api/identities/{id}/contact-details` request and Identity `GET` response include an optional `address` object. Backward compatible (address optional everywhere).
- **Tests**: new/updated tests in domain model, use case, persistence adapter IT, and controller IT.
- **No impact** to pet-service / vet-service code or their database schemas.
