package tech.aaregall.lab.petclinic.identity.infrastructure.adapters.input.http.mapper

import jakarta.inject.Singleton
import tech.aaregall.lab.petclinic.identity.application.ports.input.CreateIdentityCommand
import tech.aaregall.lab.petclinic.identity.domain.model.Address
import tech.aaregall.lab.petclinic.identity.domain.model.Identity
import tech.aaregall.lab.petclinic.identity.infrastructure.adapters.input.http.dto.request.AddressRequest
import tech.aaregall.lab.petclinic.identity.infrastructure.adapters.input.http.dto.request.CreateIdentityRequest
import tech.aaregall.lab.petclinic.identity.infrastructure.adapters.input.http.dto.response.AddressDTO
import tech.aaregall.lab.petclinic.identity.infrastructure.adapters.input.http.dto.response.ContactDetailsDTO
import tech.aaregall.lab.petclinic.identity.infrastructure.adapters.input.http.dto.response.IdentityResponse

@Singleton
class IdentityHttpMapper {

    fun mapCreateRequestToCommand(createIdentityRequest: CreateIdentityRequest) =
        CreateIdentityCommand(firstName = createIdentityRequest.firstName, lastName = createIdentityRequest.lastName)

    fun mapToResponse(identity: Identity): IdentityResponse =
        IdentityResponse(
            id = identity.id.toString(),
            firstName = identity.firstName,
            lastName = identity.lastName,
            contactDetailsDTO = identity.contactDetails?.let {
                ContactDetailsDTO(
                    it.email, it.phoneNumber,
                    address = it.address?.let { addr -> AddressDTO(addr.street, addr.city, addr.state, addr.postalCode, addr.country) }
                )
            },
            roles = identity.roles.orEmpty().map { it.name }.sorted()
        )

    fun mapAddressRequestToDomain(addressRequest: AddressRequest?): Address? =
        addressRequest?.let { Address(it.street, it.city, it.state, it.postalCode, it.country) }

}