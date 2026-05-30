## Context

The identity-service manages identities with optional contact details (email + phone number). Contact details are stored in a dedicated `contact_details` table with a 1:1 relationship to `identity`. The existing `UpdateIdentityContactDetails` use case and `PATCH /api/identities/{id}/contact-details` endpoint allow administrators to set email and phone. There is no address support today.

The domain follows clean architecture: `ContactDetails` is a pure Kotlin data class, persisted via a JPA entity through a persistence adapter implementing `ContactDetailsOutputPort`.

## Goals / Non-Goals

**Goals:**
- Add an optional `Address` value object to the `ContactDetails` domain model supporting worldwide address formats.
- Allow administrators to add, update, and remove addresses via the existing contact details endpoint.
- Maintain backward compatibility — existing API clients that omit address fields continue to work.
- Keep address storage flat (columns on `contact_details` table) since each identity has at most one address.

**Non-Goals:**
- Multiple addresses per identity (e.g., billing vs. shipping).
- Address validation or geocoding against external services.
- Propagating address data via Kafka events to pet-service or vet-service.
- Address-based search or filtering.

## Decisions

### 1. Address as an embedded value object, not a separate entity

**Decision**: Model `Address` as a value object embedded within `ContactDetails` rather than a separate table.

**Rationale**: An identity has at most one address. A separate table adds join complexity with no benefit. Flat columns on `contact_details` are simpler to query and maintain.

**Alternative considered**: Separate `address` table with FK to `contact_details`. Rejected — unnecessary indirection for a 1:1 relationship that will not become 1:N (non-goal).

### 2. All address fields are nullable at the database level

**Decision**: Add address columns as nullable to `contact_details`. The `Address` value object itself is optional on `ContactDetails`.

**Rationale**: Existing rows have no address. Making columns nullable avoids a data migration. The domain enforces that if an address is provided, required fields (street, city, country) must be non-blank.

### 3. Reuse the existing endpoint and use case

**Decision**: Extend `PATCH /api/identities/{id}/contact-details` to accept an optional `address` object rather than creating a new endpoint.

**Rationale**: Address is part of contact details conceptually. A single endpoint keeps the API surface small. Sending `"address": null` removes the address; omitting the field leaves it unchanged is not needed since the endpoint already replaces the full contact details.

### 4. Address fields

**Decision**: `street`, `city`, `state` (optional), `postal_code` (optional), `country` (required, free-text).

**Rationale**: Minimal set that covers worldwide formats. State/province is optional (not all countries use it). Postal code is optional (some countries lack them). Country is free-text rather than ISO code to avoid maintaining a country list — validation is a non-goal.

## Risks / Trade-offs

- **[No address validation]** → Accepted trade-off. Validation is a non-goal; garbage-in is possible. Mitigation: domain enforces non-blank on required fields (street, city, country).
- **[Schema migration on existing table]** → Low risk. Adding nullable columns is non-destructive and backward-compatible. Mitigation: Flyway migration adds columns with no default, existing rows get NULLs.
- **[Free-text country field]** → Could lead to inconsistent data (e.g., "US" vs "United States"). Accepted for simplicity; can be tightened later without schema change.
