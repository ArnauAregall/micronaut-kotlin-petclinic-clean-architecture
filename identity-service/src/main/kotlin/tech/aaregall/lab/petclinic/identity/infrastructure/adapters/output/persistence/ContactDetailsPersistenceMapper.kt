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
            entity.email,
            entity.phoneNumber,
            entity.street?.let { street ->
                entity.city?.let { city ->
                    entity.country?.let { country ->
                        Address(street = street, city = city, state = entity.state, postalCode = entity.postalCode, country = country)
                    }
                }
            }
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