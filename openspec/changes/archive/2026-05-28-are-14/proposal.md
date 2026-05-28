## Why

The Contact Details model currently only stores email and phone number. Real-world veterinary clinics need to send physical correspondence (invoices, appointment reminders, vaccination certificates) to pet owners and vets. Adding address support completes the contact information profile and enables downstream features like location-based search and mailing.

## What Changes

- Extend the `ContactDetails` domain model with an optional `Address` value object containing: street, city, state/province, postal code, and country.
- Add a new Flyway migration to the identity-service schema adding address columns to the `contact_details` table.
- Update the `ContactDetailsOutputPort` and its persistence adapter to handle address persistence.
- Extend the `UpdateIdentityContactDetailsCommand`, input port, and use case to accept optional address fields.
- Update the HTTP API (`PATCH /api/identities/{id}/contact-details`) request/response DTOs to include address fields.
- Update the `GET /api/identities/{id}` response to include address in the contact details payload.

## Capabilities

### New Capabilities
- `contact-details-address`: Adds address (street, city, state, postal code, country) as an optional component of contact details, with full CRUD support through the existing contact details endpoint.

### Modified Capabilities
<!-- No existing specs to modify -->

## Impact

- **identity-service domain layer**: New `Address` value object added to `ContactDetails`.
- **identity-service persistence**: New columns on `contact_details` table (nullable to preserve backward compatibility); JPA entity and mapper updated.
- **identity-service HTTP API**: Request/response DTOs extended with optional address fields. Existing clients sending only email/phone continue to work (address fields are optional).
- **Kafka events**: No change — identity events do not carry contact details.
- **pet-service / vet-service**: No direct impact — they do not consume contact details from identity events.
