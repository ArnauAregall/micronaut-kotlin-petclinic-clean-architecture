## Why

The `ContactDetails` model currently only holds `email` and `phoneNumber`. Pet Owners and Vets need a complete postal address for correspondence, billing, and regulatory compliance. Adding address support to the identity-service allows all downstream services (pet-service, vet-service) to benefit from richer contact information.

## What Changes

- Extend the `ContactDetails` domain model with an `Address` value object supporting worldwide addresses (street line 1, street line 2, city, state/province, postal code, country).
- Add a new Flyway migration to persist address columns in the `contact_details` table.
- Update the `UpdateIdentityContactDetailsCommand`, input/output ports, use case, persistence adapter, and HTTP controller to support setting, updating, and clearing address fields.
- Address fields are optional — existing identities without an address remain valid.

## Capabilities

### New Capabilities
- `contact-details-address`: Add, update, and remove a postal address as part of an identity's contact details.

### Modified Capabilities
<!-- No existing spec files to modify -->

## Impact

- **identity-service domain layer**: `ContactDetails` gains an optional `Address` value object.
- **identity-service application layer**: `UpdateIdentityContactDetailsCommand` and ports updated with address fields.
- **identity-service persistence**: New columns added to `contact_details` table via Flyway migration; JPA entity and mapper updated.
- **identity-service HTTP API**: `PATCH /api/identities/{id}/contact-details` request/response DTOs extended with address fields.
- **Downstream services**: pet-service and vet-service are unaffected — they do not consume or store contact details directly.
- **No breaking changes**: Address fields are optional; existing API consumers continue to work without modification.
