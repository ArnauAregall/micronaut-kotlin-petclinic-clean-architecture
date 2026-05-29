## 1. Domain Model

- [x] 1.1 Create `Address` data class in `identity-service/domain/model/` with fields: street, city, state, postalCode, country — all non-blank validated via `init { require(...) }`
- [x] 1.2 Add optional `address: Address?` field to the `ContactDetails` data class
- [x] 1.3 Update `ContactDetailsTest` unit test to cover Address presence and validation

## 2. Database Migration

- [x] 2.1 Create `V6__add-address-to-contact-details.sql` adding nullable columns (street, city, state, postal_code, country) and a CHECK constraint enforcing all-or-nothing

## 3. Application Layer

- [x] 3.1 Update `UpdateIdentityContactDetailsCommand` to include optional address fields (street, city, state, postalCode, country)
- [x] 3.2 Update `UpdateIdentityContactDetailsUseCase` to pass the address through to the output port
- [x] 3.3 Update `UpdateIdentityContactDetailsUseCaseTest` to cover cases with and without address

## 4. Persistence Adapter

- [x] 4.1 Add address columns to `ContactDetailsJpaEntity`
- [x] 4.2 Update `ContactDetailsPersistenceMapper` to map between domain `Address` and JPA entity address fields
- [x] 4.3 Update `ContactDetailsPersistenceAdapter` to persist address data
- [x] 4.4 Update `ContactDetailsPersistenceMapperTest` to cover address mapping
- [x] 4.5 Update `ContactDetailsPersistenceAdapterIT` to cover persisting and clearing address

## 5. HTTP Layer

- [x] 5.1 Update `UpdateIdentityContactDetailsRequest` DTO to include an optional `address` object with fields: street, city, state, postal_code, country
- [x] 5.2 Update `ContactDetailsDTO` (in `IdentityResponse`) to include the address in the GET response
- [x] 5.3 Update `IdentityHttpMapper` to map address between domain and DTOs
- [x] 5.4 Update `IdentityController` to pass address fields from request to command

## 6. Integration Tests

- [x] 6.1 Update `IdentityControllerIT` — add test for PATCH with valid address (204)
- [x] 6.2 Update `IdentityControllerIT` — add test for PATCH with partial/invalid address (400)
- [x] 6.3 Update `IdentityControllerIT` — add test for PATCH removing address (204)
- [x] 6.4 Update `IdentityControllerIT` — add test for GET returning address in response
- [x] 6.5 Update `IdentityControllerIT` — add test for GET returning null address
