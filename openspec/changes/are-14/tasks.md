## 1. Domain Layer

- [x] 1.1 Create `Address` value object in `identity-service/domain/model/` with fields `streetLine1`, `streetLine2`, `city`, `stateProvince`, `postalCode`, `country` and `init` validation requiring non-blank `city` and `country`
- [x] 1.2 Add optional `address: Address?` field to the `ContactDetails` data class

## 2. Application Layer

- [x] 2.1 Update `UpdateIdentityContactDetailsCommand` to include optional address fields
- [x] 2.2 Update `UpdateIdentityContactDetailsUseCase` to pass address through to the output port

## 3. Persistence Layer

- [x] 3.1 Create Flyway migration `V6__add-address-to-contact-details.sql` adding nullable address columns to `contact_details` table
- [x] 3.2 Add address columns to `ContactDetailsJpaEntity`
- [x] 3.3 Update `ContactDetailsPersistenceMapper` to map `Address` value object to/from JPA entity fields
- [x] 3.4 Update `ContactDetailsPersistenceAdapter` to handle address persistence (set/clear)

## 4. HTTP Layer

- [x] 4.1 Update `UpdateIdentityContactDetailsRequest` DTO to include optional `address` nested object
- [x] 4.2 Update identity response DTO and `IdentityHttpMapper` to include address in GET response
- [x] 4.3 Update `IdentityController` to pass address fields from request to command

## 5. Tests

- [x] 5.1 Add unit tests for `Address` value object validation
- [x] 5.2 Update `UpdateIdentityContactDetailsUseCaseTest` to cover address scenarios
- [x] 5.3 Update `ContactDetailsPersistenceMapperTest` to cover address mapping
- [x] 5.4 Update `ContactDetailsPersistenceAdapterIT` to cover address persistence (add, update, clear)
- [x] 5.5 Update `IdentityControllerIT` to cover address in PATCH and GET endpoints (happy path, null address, validation error)
