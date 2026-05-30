## 1. Domain Layer

- [x] 1.1 Create `Address` value object data class in `identity-service/src/main/kotlin/tech/aaregall/lab/petclinic/identity/domain/model/Address.kt` with fields: `street`, `city`, `state` (nullable), `postalCode` (nullable), `country`; enforce non-blank on required fields via `init { require(...) }`
- [x] 1.2 Add optional `address: Address?` field to the existing `ContactDetails` data class
- [x] 1.3 Write unit test for `Address` validation in `identity-service/src/test/kotlin/tech/aaregall/lab/petclinic/identity/domain/model/AddressTest.kt`

## 2. Database Migration

- [x] 2.1 Create Flyway migration `V6__add-address-to-contact-details.sql` adding nullable columns `street`, `city`, `state`, `postal_code`, `country` to the `contact_details` table

## 3. Application Layer

- [x] 3.1 Update `UpdateIdentityContactDetailsCommand` to include optional address fields
- [x] 3.2 Update `UpdateIdentityContactDetailsUseCase` to pass address through to the output port
- [x] 3.3 Update `UpdateIdentityContactDetailsUseCaseTest` unit test to cover address scenarios

## 4. Persistence Layer

- [x] 4.1 Add address columns to `ContactDetailsJpaEntity` (nullable fields: `street`, `city`, `state`, `postalCode`, `country`)
- [x] 4.2 Update `ContactDetailsPersistenceMapper` to map `Address` between domain and JPA entity
- [x] 4.3 Update `ContactDetailsPersistenceAdapter` to handle address in `updateIdentityContactDetails`
- [x] 4.4 Update `ContactDetailsPersistenceMapperTest` to cover address mapping
- [x] 4.5 Update `ContactDetailsPersistenceAdapterIT` to cover persisting and loading address data

## 5. HTTP Layer

- [x] 5.1 Update `UpdateIdentityContactDetailsRequest` DTO to include optional `address` object
- [x] 5.2 Update `IdentityResponse` (or its contact details sub-DTO) to include address in the response
- [x] 5.3 Update `IdentityHttpMapper` to map address between DTOs and domain/commands
- [x] 5.4 Update `IdentityControllerIT` to cover: update with address, update without address (removes it), load identity with/without address

## 6. Verification

- [x] 6.1 Run `./gradlew :identity-service:test` and confirm all tests pass
