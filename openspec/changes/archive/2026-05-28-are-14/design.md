## Context

The identity-service manages `ContactDetails` as a value object associated 1:1 with an `Identity`. Currently it holds only `email` and `phoneNumber`. The `contact_details` table stores these two columns alongside `identity_id` and `created_by`. The existing `PATCH /api/identities/{id}/contact-details` endpoint creates or updates contact details for an identity.

The feature adds an optional `Address` value object to `ContactDetails`, persisted in the same `contact_details` table as nullable columns.

## Goals / Non-Goals

**Goals:**
- Add a worldwide address (street, city, state, postal code, country) to contact details.
- Address is optional — identities can have contact details with only email/phone.
- Fully manageable via the existing `PATCH /api/identities/{id}/contact-details` endpoint.
- Address can be set, updated, or cleared (set to null) through the same endpoint.
- Backward-compatible: existing API clients that omit address fields continue to work.

**Non-Goals:**
- Address validation or geocoding (no external service calls).
- Separate endpoint for address management — it lives within contact details.
- Propagating address to pet-service or vet-service via Kafka events.
- Supporting multiple addresses per identity.

## Decisions

### 1. Address as a value object embedded in ContactDetails

Address is modeled as a nullable `Address` data class within `ContactDetails`. This keeps the domain simple — address has no independent identity or lifecycle.

**Alternative considered**: Separate `Address` entity with its own table. Rejected because address has no meaning outside of contact details and a 1:1 relationship doesn't warrant a separate table.

### 2. Nullable columns in the existing `contact_details` table

All address columns (`street`, `city`, `state`, `postal_code`, `country`) are added as nullable `VARCHAR` columns to the existing table. This avoids a JOIN for every contact details load and keeps the persistence adapter straightforward.

**Alternative considered**: Separate `address` table with FK to `contact_details`. Rejected for the same reason as decision 1 — unnecessary complexity for a value object.

### 3. Optional address in the API contract

The request DTO includes an optional nested `address` object. When omitted or null, the address is cleared. When provided, all address fields within it are required (you can't have a city without a country).

**Alternative considered**: Flat address fields at the same level as email/phone. Rejected because nesting makes the API clearer and allows atomic set/clear semantics.

### 4. All address fields required when address object is present

When the `address` JSON object is provided in the request, all five fields (street, city, state, postal_code, country) MUST be non-blank. This avoids partial/inconsistent address data.

## Risks / Trade-offs

- **Schema migration on existing data** → All new columns are nullable, so existing rows remain valid. No data backfill needed.
- **Address fields are free-text** → No enum for country or state. Simpler but less structured. Acceptable for this scope; can be tightened later with validation rules.
- **Single address per identity** → Sufficient for the petclinic domain. If multiple addresses are needed later, a separate entity would be required (breaking change).
