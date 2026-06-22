package tech.aaregall.lab.petclinic.identity.infrastructure.adapters.input.http.mapper

import jakarta.inject.Singleton
import tech.aaregall.lab.petclinic.identity.application.ports.input.CreateIdentityCommand
import tech.aaregall.lab.petclinic.identity.application.ports.input.UpdateIdentityContactDetailsCommandAddress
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

    fun mapAddressRequestToCommandAddress(addressRequest: AddressRequest?): UpdateIdentityContactDetailsCommandAddress? =
        addressRequest?.let {
            UpdateIdentityContactDetailsCommandAddress(
                line = it.line,
                city = it.city,
                stateOrRegion = it.stateOrRegion,
                postalCode = it.postalCode,
                countryCode = it.countryCode
            )
        }

    fun mapToResponse(identity: Identity): IdentityResponse =
        IdentityResponse(
            id = identity.id.toString(),
            firstName = identity.firstName,
            lastName = identity.lastName,
            contactDetailsDTO = identity.contactDetails?.let {
                ContactDetailsDTO(it.email, it.phoneNumber, mapAddressToDTO(it.address))
            },
            roles = identity.roles.orEmpty().map { it.name }.sorted()
        )

    private fun mapAddressToDTO(address: Address?): AddressDTO? =
        address?.let {
            AddressDTO(
                line = it.line,
                city = it.city,
                stateOrRegion = it.stateOrRegion,
                postalCode = it.postalCode,
                countryCode = it.countryCode
            )
        }

}
