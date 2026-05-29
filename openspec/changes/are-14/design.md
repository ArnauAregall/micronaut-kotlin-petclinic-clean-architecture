## Context

The identity-service manages `ContactDetails` as an optional component of an `Identity`. Currently it holds only `email` and `phoneNumber` — both required when contact details exist. The data is stored in a `contact_details` table with a one-to-one FK to `identity`. The `PATCH /api/identities/{id}/contact-details` endpoint allows administrators to set or update these fields.

Address is a common requirement for veterinary clinics (appointment letters, billing, regulatory records). The identity bounded context is the natural owner since it already manages contact information for all identity types (Pet Owners and Vets).

## Goals / Non-Goals

**Goals:**
- Add an optional `Address` value object to `ContactDetails` with worldwide-compatible fields: street, city, state, postalCode, country.
- Allow administrators to add, update, or remove the address via the existing contact-details endpoint.
- Maintain backward compatibility — existing API clients that omit address fields continue to work.

**Non-Goals:**
- Address validation or geocoding (no external address-validation service).
- Separate CRUD endpoint for address — it is managed as part of contact details.
- Propagating address data to pet-service or vet-service via Kafka events.
- Supporting multiple addresses per identity.

## Decisions

### 1. Address as nullable value object inside ContactDetails

Address is modelled as a nullable `Address` data class within `ContactDetails`. When `null`, the identity has no address. This keeps the domain model simple and avoids a separate aggregate.

**Alternative considered**: Separate `Address` entity with its own table and lifecycle. Rejected because address has no independent identity — it only exists as part of contact details.

### 2. Flat columns on the existing `contact_details` table

Add nullable columns (`street`, `city`, `state`, `postal_code`, `country`) directly to the `contact_details` table rather than a separate `address` table.

**Alternative considered**: Dedicated `address` table with FK to `contact_details`. Rejected because it adds join complexity for a simple value object that is always loaded with contact details.

### 3. All address fields required when address is provided

If any address field is supplied, all five fields (street, city, state, postalCode, country) must be present. This avoids partial/invalid addresses. Removal is done by sending `null` for the address object.

### 4. Extend existing endpoint rather than new endpoint

The `PATCH /api/identities/{id}/contact-details` endpoint gains an optional `address` field in the request body. This keeps the API surface minimal and consistent with the current design where contact details are managed atomically.

## Risks / Trade-offs

- [Risk] Nullable columns allow inconsistent state at DB level (e.g., `street` set but `city` null) → Mitigation: Application-level validation ensures all-or-nothing; a CHECK constraint in the migration enforces this at DB level.
- [Risk] Adding columns to existing table requires migration on production data → Mitigation: All new columns are nullable with no default, so the migration is non-locking on PostgreSQL.
- [Trade-off] No address normalization — users can enter free-text. Acceptable for MVP; validation service can be added later without schema changes.
