## Context

Contact Details live exclusively in the **identity-service** as a value object on the `Identity` aggregate: `ContactDetails(email, phoneNumber)`. They are persisted in the `contact_details` table (PK = `identity_id`, 1:1 with `identity`), exposed via `PATCH /api/identities/{id}/contact-details` (upsert, returns `204`) and read back in the `IdentityResponse.contact_details` block.

Pet Owners (pet-service) and Vets (vet-service) are **downstream projections** of Identity, kept in sync through the `identity` Kafka topic. They do not store contact details themselves and only react to role/deletion changes. Therefore "addresses for both Pet Owners and Vets" is satisfied by adding the address to the Identity's Contact Details — the single source of truth — with **no changes to pet-service or vet-service**.

The codebase follows clean architecture with a strict layer order (domain → application ports → use case → persistence → HTTP → migration → tests), pure framework-free domain models, `fun interface` input/output ports with Command data classes, `@UseCase` internal use cases, JPA persistence with a dedicated mapper, and additive, intent-named Flyway migrations. AGENTS.md documents these conventions.

## Goals / Non-Goals

**Goals:**
- Add an optional, worldwide-capable `Address` to `ContactDetails`.
- Let an administrator add / update / remove the address via the existing Contact Details update flow and HTTP endpoint.
- Persist the address additively (nullable columns) without breaking existing rows or the existing API.
- Keep domain validation pure and tolerant of international address formats.
- Preserve test coverage at every layer (domain, use case, persistence, controller).

**Non-Goals:**
- No changes to pet-service or vet-service code or schemas; no new Kafka event payload contract for addresses (the existing identity events already cover create/update/delete of the Identity).
- No address verification/geocoding against external providers.
- No separate Address management endpoint — address is managed as part of Contact Details.
- No multi-address support (one address per Contact Details, mirroring the existing 1:1 model).

## Decisions

### Decision: Model `Address` as a nested value object inside `ContactDetails`
Add `Address(line, city, stateOrRegion?, postalCode, countryCode)` as a pure Kotlin data class with `init` validation, and add a nullable `address: Address? = null` to `ContactDetails`.

- **Why:** Matches the existing value-object style (`ContactDetails` itself validates in `init`), keeps the address inside the aggregate it belongs to, and makes "no address" naturally representable as `null`. Optionality (`= null`) keeps existing `ContactDetails(email, phoneNumber)` call sites compiling.
- **Alternatives considered:** A top-level `Address` entity with its own table/PK — rejected as overkill for a 1:1, owned-lifecycle value; complicates removal semantics. Flattening address fields directly onto `ContactDetails` — rejected; loses cohesion and validation locality.

### Decision: Worldwide coverage via ISO 3166-1 alpha-2 country code + optional state/region
Require non-blank `line`, `city`, `postalCode`, and a validated two-letter uppercase `countryCode`; keep `stateOrRegion` optional.

- **Why:** A single free-form line plus city/postal/country is the minimal globally-portable shape; many countries lack states/provinces, so that field must be optional. ISO 3166-1 alpha-2 is a compact, well-known standard validatable with `java.util.Locale.getISOCountries()` — no new dependency.
- **Alternatives considered:** Structured street/number fields — rejected; not globally portable. Free-form single text blob — rejected; loses queryability and structured API. No country validation — rejected; "worldwide" still benefits from a canonical country code.

### Decision: Express add/update/remove through the existing upsert flow
Extend `UpdateIdentityContactDetailsCommand` and `UpdateIdentityContactDetailsRequest` with an optional address. Presence ⇒ add/update; absence (null) ⇒ remove. The `ContactDetailsOutputPort.updateIdentityContactDetails(identity, contactDetails)` signature is unchanged; the adapter sets or clears the address columns based on whether `contactDetails.address` is null.

- **Why:** Reuses the proven upsert path and a single endpoint, satisfying "add / update / remove" without new ports or routes. Removal-by-omission keeps the PATCH semantics simple and idempotent.
- **Alternatives considered:** Separate `DELETE .../contact-details/address` and `POST` endpoints — rejected; more surface area, inconsistent with the current single-PATCH design. A PATCH-merge semantics (omitted = keep) — rejected; harder to express explicit removal and ambiguous with absent fields. We adopt replace semantics: the PATCH body fully describes the desired Contact Details state.

### Decision: Additive Flyway migration adding nullable address columns
Add a new migration `V*__alter-contact-details-add-address.sql` with `ALTER TABLE contact_details ADD COLUMN IF NOT EXISTS` for `address_line`, `address_city`, `address_state` (nullable), `address_postal_code`, `address_country_code`. All nullable so existing rows remain valid and "no address" is `NULL`.

- **Why:** Follows the repo convention (never edit committed migrations; additive, intent-named scripts). Nullable columns model optionality and removal (set back to NULL).
- **Alternatives considered:** A separate `contact_details_address` table — rejected; unnecessary join for an owned 1:1 value, and complicates the mapper/adapter. JSON column — rejected; loses column-level typing/validation and is inconsistent with the existing flat schema.

### Decision: Map address fields in the persistence mapper/adapter; clear on removal
The mapper maps the five columns ↔ `Address`; the adapter, on update, sets all five columns from `contactDetails.address` or sets them to `null` when the address is absent (the removal path).

- **Why:** Keeps mapping logic in one place per existing pattern and makes removal an explicit, tested branch in the adapter's update method.

## Risks / Trade-offs

- **Replace (not merge) PATCH semantics could surprise clients that omit the address expecting it to persist** → Documented in the spec and proposal: the PATCH body fully describes desired state; address omitted ⇒ removed. Controller/IT tests assert both add and remove paths.
- **ISO country validation could reject obscure-but-valid codes or drift over time** → Validate against the JDK's `Locale.getISOCountries()` (matches the running JVM's ISO data); keep `stateOrRegion` free-form to avoid over-constraining international formats.
- **Postal-code formats vary worldwide; strict regex would break coverage** → Only require non-blank with a reasonable max length; no format regex, preserving worldwide coverage.
- **Existing rows have no address after migration** → Columns are nullable; domain treats `null` address as valid; no backfill needed.
- **Downstream (pet/vet) consumers don't receive the address** → Out of scope by design; the Identity remains the source of truth. If a future ticket needs address in projections, the identity event payload can be extended then.

## Migration Plan

1. Deploy the additive Flyway migration (nullable columns) — safe on existing data, no downtime.
2. Deploy identity-service with the extended domain/application/HTTP layers (backward-compatible API).
3. Rollback: the migration is additive; reverting the service code leaves the unused nullable columns in place (harmless). A down-migration is unnecessary but the columns could be dropped in a later script if desired.

## Open Questions

- None blocking. Postal-code max length and exact column sizes are finalized in tasks (proposed: line 250, city 100, state 100, postal 20, country_code CHAR(2)).
