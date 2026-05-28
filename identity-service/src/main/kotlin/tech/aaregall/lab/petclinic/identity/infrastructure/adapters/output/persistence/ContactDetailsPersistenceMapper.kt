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
            entity.email, entity.phoneNumber,
            address = if (entity.street != null && entity.city != null && entity.state != null && entity.postalCode != null && entity.country != null)
                Address(entity.street!!, entity.city!!, entity.state!!, entity.postalCode!!, entity.country!!)
            else null
        )

    fun mapToEntity(identity: Identity, contactDetails: ContactDetails): ContactDetailsJpaEntity =
        ContactDetailsJpaEntity(
            identityId = UUID.fromString(identity.id.toString()),
            email = contactDetails.email,
            phoneNumber = contactDetails.phoneNumber,
            street = contactDetails.address?.street,
            city = contactDetails.address?.city,
            state = contactDetails.address?.state,
            postalCode = contactDetails.address?.postalCode,
            country = contactDetails.address?.country
        )

}