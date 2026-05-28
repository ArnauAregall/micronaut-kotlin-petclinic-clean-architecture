## 1. Domain Model

- [x] 1.1 Create `Address` value object in `identity-service/domain/model/` with fields: street, city, state, postalCode, country — all non-blank validated via `init { require(...) }`
- [x] 1.2 Add optional `address: Address?` field to the existing `ContactDetails` data class
- [x] 1.3 Write unit tests for `Address` (blank field rejection) and updated `ContactDetails` (with/without address)

## 2. Database Migration

- [x] 2.1 Create Flyway migration `V6__add-address-to-contact-details.sql` adding nullable columns: `street`, `city`, `state`, `postal_code`, `country` to the `contact_details` table

## 3. Persistence Layer

- [x] 3.1 Add address columns to `ContactDetailsJpaEntity` (nullable fields)
- [x] 3.2 Update `ContactDetailsPersistenceMapper` to map between domain `Address` and JPA entity address fields
- [x] 3.3 Update `ContactDetailsPersistenceAdapter` to handle address in `updateIdentityContactDetails`
- [x] 3.4 Update `ContactDetailsPersistenceAdapterIT` to cover persisting/clearing address

## 4. Application Layer

- [x] 4.1 Add optional address fields to `UpdateIdentityContactDetailsCommand`
- [x] 4.2 Update `UpdateIdentityContactDetailsUseCase` to pass address through to the output port
- [x] 4.3 Update `UpdateIdentityContactDetailsUseCaseTest` to cover address scenarios

## 5. HTTP API Layer

- [x] 5.1 Update `UpdateIdentityContactDetailsRequest` DTO to include an optional nested `address` object with validated fields
- [x] 5.2 Update `IdentityResponse` (or its contact details sub-DTO) to include the address in GET responses
- [x] 5.3 Update `IdentityHttpMapper` to map address between DTOs and commands/domain
- [x] 5.4 Update `IdentityControllerIT` to test: set address, clear address, invalid address rejected, address in GET response
