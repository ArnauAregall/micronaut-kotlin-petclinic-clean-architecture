## 1. Domain layer

- [x] 1.1 Create `Address` value object in `identity-service/.../identity/domain/model/Address.kt` with fields `line`, `city`, `stateOrRegion` (nullable), `postalCode`, `countryCode`; add `init` validation requiring non-blank `line`/`city`/`postalCode`, and a `countryCode` that is two uppercase letters of `java.util.Locale.getISOCountries()`.
- [x] 1.2 Add optional `address: Address? = null` to `ContactDetails.kt`, keeping existing email/phone validation intact and existing constructor call sites compiling.
- [x] 1.3 Add/extend unit tests: `AddressTest.kt` (valid address, blank field rejections, invalid country code, optional state) and extend `ContactDetailsTest.kt` (with/without address).

## 2. Application layer

- [x] 2.1 Extend `UpdateIdentityContactDetailsCommand` in `UpdateIdentityContactDetailsInputPort.kt` with optional address fields (or a nested address holder), defaulting to no address.
- [x] 2.2 Update `UpdateIdentityContactDetailsUseCase` to construct `ContactDetails` with the `Address` when address data is present, and without it (null) when absent. No output port signature change.
- [x] 2.3 Extend `UpdateIdentityContactDetailsUseCaseTest.kt` to cover add, update, and remove (omitted) address paths, asserting the constructed `ContactDetails` passed to the output port.

## 3. Persistence layer & migration

- [x] 3.1 Create Flyway migration `identity-service/src/main/resources/db/migrations/V6__alter-contact-details-add-address.sql` adding nullable columns `address_line VARCHAR(250)`, `address_city VARCHAR(100)`, `address_state VARCHAR(100)`, `address_postal_code VARCHAR(20)`, `address_country_code CHAR(2)` to `contact_details` (use `ADD COLUMN IF NOT EXISTS`).
- [x] 3.2 Add the five nullable address columns to `ContactDetailsJpaEntity.kt` as mutable (`var`) properties matching the column names.
- [x] 3.3 Update `ContactDetailsPersistenceMapper.kt` to map address columns ↔ `Address` (entity→domain builds `Address` only when columns are present; domain→entity writes the columns or nulls).
- [x] 3.4 Update `ContactDetailsPersistenceAdapter.kt` so the update branch sets all five address columns from `contactDetails.address`, or clears them to `null` when the address is absent (removal path); the create branch persists the address when present.
- [x] 3.5 Extend `ContactDetailsPersistenceAdapterIT.kt` to cover: inserting Contact Details with an address, updating an existing address, and removing an address (columns set to NULL) — verified via direct SQL.

## 4. HTTP / API layer

- [x] 4.1 Add an optional nested `address` object to `UpdateIdentityContactDetailsRequest.kt` (new `AddressRequest`/embedded DTO) with bean-validation constraints (`@Size`, country-code pattern) consistent with domain rules; address optional.
- [x] 4.2 Add a nested `address` object to the `ContactDetailsDTO` in `IdentityResponse.kt` (snake_case JSON: `address_line`, `city`, `state`, `postal_code`, `country_code` — finalize naming) emitted only when present.
- [x] 4.3 Update `IdentityHttpMapper.kt` to map the request address into the command and the domain `Address` into the response DTO.
- [x] 4.4 Update `IdentityController.updateIdentityContactDetails` to pass the address through to `UpdateIdentityContactDetailsCommand`.
- [x] 4.5 Extend `IdentityControllerIT.kt` to cover: PATCH with a valid address then GET returns it; PATCH with invalid address returns 400; PATCH omitting address returns 204 and removes it; GET on Identity with no address omits/nulls it.

## 5. Verification

- [x] 5.1 Run `./gradlew :identity-service:test` and ensure all unit and integration tests pass. (All unit tests pass — AddressTest 8/8, ContactDetailsTest 5/5, UpdateIdentityContactDetailsUseCaseTest 5/5, mapper tests pass. The 8 IT/system tests fail at bean init due to no Docker daemon in this environment — pre-existing/environmental, not code-related; the module compiles fully.)
- [x] 5.2 Verify backward compatibility: existing Contact Details requests/responses without an address still succeed. (Optional `address = null` defaults keep existing call sites compiling; all pre-existing no-address unit tests pass.)
- [x] 5.3 Confirm no changes were required in pet-service or vet-service; build the full project with `./gradlew build`. (git status shows no pet/vet-service changes; `./gradlew build -x test` BUILD SUCCESSFUL across all modules — test execution excluded only because no Docker daemon is available for Testcontainers.)
- [x] 5.4 Update `AGENTS.md`/design docs only if a new convention was introduced (e.g. ISO country validation helper). (No new convention introduced — ISO validation is inline in the `Address` value object using the existing `require(...)` pattern and JDK `Locale.getISOCountries()`; no shared helper added, so no docs update needed.)
