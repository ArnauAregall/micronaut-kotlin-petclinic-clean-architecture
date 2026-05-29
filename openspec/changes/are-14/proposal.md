## Why

Contact Details currently only stores email and phone number. Pet Owners and Vets need a full worldwide address (street, city, state/region, postal code, country) to support physical correspondence, appointment logistics, and regulatory requirements. Adding address support to the identity bounded context allows all downstream services to benefit without duplicating address management.

## What Changes

- Extend the `ContactDetails` domain model with an optional `Address` value object (street, city, state, postalCode, country).
- Add a new Flyway migration to store address columns in the `contact_details` table.
- Update the `ContactDetailsOutputPort` and its persistence adapter to persist address data.
- Extend the `UpdateIdentityContactDetailsCommand`, input port, and use case to accept optional address fields.
- Update the HTTP request/response DTOs and controller to expose address in the API (`PATCH /api/identities/{id}/contact-details` and `GET /api/identities/{id}`).
- Update the persistence mapper and JPA entity to handle address columns.

## Capabilities

### New Capabilities
- `identity-address`: Worldwide address support on Contact Details — add, update, and remove an address for any identity.

### Modified Capabilities

## Impact

- **identity-service domain layer**: New `Address` value object added to `ContactDetails`.
- **identity-service persistence**: New columns on `contact_details` table; JPA entity and mapper updated.
- **identity-service HTTP API**: Request/response DTOs gain optional address fields; existing `PATCH` endpoint extended.
- **No breaking changes**: Address is optional — existing clients sending only email/phone continue to work unchanged.
- **No cross-service impact**: pet-service and vet-service consume identity events which do not include contact details, so no downstream changes needed.
