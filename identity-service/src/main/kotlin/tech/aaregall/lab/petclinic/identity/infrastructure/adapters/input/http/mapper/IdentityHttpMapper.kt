package tech.aaregall.lab.petclinic.identity.infrastructure.adapters.input.http.mapper

import jakarta.inject.Singleton
import tech.aaregall.lab.petclinic.identity.application.ports.input.CreateIdentityCommand
import tech.aaregall.lab.petclinic.identity.domain.model.Identity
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
                    email = it.email,
                    phoneNumber = it.phoneNumber,
                    address = it.address?.let { addr ->
                        AddressDTO(
                            streetLine1 = addr.streetLine1,
                            streetLine2 = addr.streetLine2,
                            city = addr.city,
                            stateProvince = addr.stateProvince,
                            postalCode = addr.postalCode,
                            country = addr.country
                        )
                    }
                )
            },
            roles = identity.roles.orEmpty().map { it.name }.sorted()
        )

}
