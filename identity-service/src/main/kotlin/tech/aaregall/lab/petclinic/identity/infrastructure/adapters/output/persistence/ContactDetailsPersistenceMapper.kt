package tech.aaregall.lab.petclinic.identity.infrastructure.adapters.output.persistence

import jakarta.inject.Singleton
import tech.aaregall.lab.petclinic.identity.domain.model.Address
import tech.aaregall.lab.petclinic.identity.domain.model.ContactDetails
import tech.aaregall.lab.petclinic.identity.domain.model.Identity
import java.util.UUID

@Singleton
internal class ContactDetailsPersistenceMapper {

    fun mapToDomain(entity: ContactDetailsJpaEntity): ContactDetails =
        ContactDetails(
            email = entity.email,
            phoneNumber = entity.phoneNumber,
            address = entity.city?.let {
                Address(
                    streetLine1 = entity.streetLine1,
                    streetLine2 = entity.streetLine2,
                    city = it,
                    stateProvince = entity.stateProvince,
                    postalCode = entity.postalCode,
                    country = entity.country!!
                )
            }
        )

    fun mapToEntity(identity: Identity, contactDetails: ContactDetails): ContactDetailsJpaEntity =
        ContactDetailsJpaEntity(
            identityId = UUID.fromString(identity.id.toString()),
            email = contactDetails.email,
            phoneNumber = contactDetails.phoneNumber,
            streetLine1 = contactDetails.address?.streetLine1,
            streetLine2 = contactDetails.address?.streetLine2,
            city = contactDetails.address?.city,
            stateProvince = contactDetails.address?.stateProvince,
            postalCode = contactDetails.address?.postalCode,
            country = contactDetails.address?.country
        )

}
