## Why

The Contact Details domain currently only stores email and phone number. Administrators need to manage full postal addresses for identities (Pet Owners and Vets) to support correspondence, appointment logistics, and regulatory requirements. Adding address support completes the contact information model.

## What Changes

- Add an `Address` value object to the Contact Details domain model supporting worldwide address formats (street, city, state/region, postal code, country).
- Extend the `ContactDetails` domain model to include an optional `Address`.
- Add a new Flyway migration to store address fields in the `contact_details` table.
- Extend the existing `UpdateIdentityContactDetails` use case and HTTP endpoint to accept optional address data.
- Update the persistence layer (JPA entity, mapper, adapter) to handle address fields.
- Update the HTTP layer (request/response DTOs, mapper) to expose address data.

## Capabilities

### New Capabilities
- `contact-details-address`: Manage a full postal address (add, update, remove) as part of an identity's contact details.

### Modified Capabilities

## Impact

- **Domain layer**: `ContactDetails` data class gains an optional `Address` value object.
- **Database**: New nullable columns on the existing `contact_details` table (no breaking schema change).
- **HTTP API**: The `PATCH /api/identities/{id}/contact-details` request/response gains optional address fields. Existing clients omitting address fields are unaffected (backward-compatible).
- **Persistence**: `ContactDetailsJpaEntity`, mapper, and adapter updated to persist/load address fields.
- **No Kafka impact**: Address data is local to identity-service; no new events required.
