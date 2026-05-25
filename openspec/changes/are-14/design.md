## Context

The identity-service manages `ContactDetails` as a one-to-one relationship with `Identity`. Currently it stores only `email` and `phoneNumber`. The `contact_details` table is keyed by `identity_id` (FK to `identity`). The existing `PATCH /api/identities/{id}/contact-details` endpoint creates or updates contact details for an identity.

The domain model `ContactDetails` is a pure Kotlin data class with `init` validation. The persistence layer uses a JPA entity (`ContactDetailsJpaEntity`) mapped via a `ContactDetailsPersistenceMapper`. The use case `UpdateIdentityContactDetailsUseCase` orchestrates the update through `ContactDetailsOutputPort`.

## Goals / Non-Goals

**Goals:**
- Add an optional `Address` value object to `ContactDetails` supporting worldwide postal addresses.
- Allow administrators to set, update, or clear the address via the existing `PATCH /api/identities/{id}/contact-details` endpoint.
- Maintain backward compatibility — existing API consumers that omit address fields continue to work.

**Non-Goals:**
- Address validation or geocoding (no external service calls to validate addresses).
- Separate CRUD endpoint for address (it remains part of contact details).
- Propagating address data to pet-service or vet-service via Kafka events.
- Supporting multiple addresses per identity.

## Decisions

**1. Address as an optional embedded value object (not a separate entity/table)**

Address columns are added directly to the `contact_details` table as nullable columns. This avoids an extra join and keeps the one-to-one relationship simple.

*Alternative considered*: Separate `address` table with FK to `contact_details`. Rejected because a single address per identity doesn't warrant the complexity of an additional table and join.

**2. Address fields**

| Field          | Column            | Type          | Nullable | Notes                                    |
|----------------|-------------------|---------------|----------|------------------------------------------|
| streetLine1    | street_line_1     | VARCHAR(255)  | YES      | Primary street address                   |
| streetLine2    | street_line_2     | VARCHAR(255)  | YES      | Apartment, suite, unit, etc.             |
| city           | city              | VARCHAR(100)  | YES      | City / locality                          |
| stateProvince  | state_province    | VARCHAR(100)  | YES      | State, province, region                  |
| postalCode     | postal_code       | VARCHAR(20)   | YES      | ZIP / postal code                        |
| country        | country           | VARCHAR(100)  | YES      | Country name                             |

All address fields are nullable at the database level. The domain `Address` value object requires at least `city` and `country` to be non-blank when an address is provided, but the entire address is optional on `ContactDetails`.

**3. API contract — address is an optional nested object**

The request/response DTO includes an `address` field as a nullable JSON object. When `null` or absent, the address is cleared/not set. When present, it must contain at least `city` and `country`.

**4. No Kafka event changes**

Identity events (`IdentityCreatedEvent`, `IdentityUpdatedEvent`) do not carry contact details today. This change does not alter event payloads.

## Risks / Trade-offs

- **[Wide table]** Adding 6 nullable columns to `contact_details` increases row width. → Acceptable for a single-address model; no performance concern at expected scale.
- **[Partial updates]** Sending `address: null` clears the address entirely. There is no partial address update (e.g., change only city). → Keeps the API simple; the client always sends the full address object or null.
- **[No address validation]** Invalid addresses (e.g., wrong postal code for country) are accepted. → Out of scope; can be added later as a separate concern.
