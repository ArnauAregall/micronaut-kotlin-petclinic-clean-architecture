package tech.aaregall.lab.petclinic.identity.infrastructure.adapters.output.persistence

import jakarta.inject.Singleton
import tech.aaregall.lab.petclinic.identity.domain.model.Address
import tech.aaregall.lab.petclinic.identity.domain.model.ContactDetails
import tech.aaregall.lab.petclinic.identity.domain.model.Identity
import java.util.UUID

@Singleton
internal class ContactDetailsPersistenceMapper {

    fun mapToDomain(entity: ContactDetailsJpaEntity): ContactDetails =
        ContactDetails(entity.email, entity.phoneNumber, mapAddressToDomain(entity))

    fun mapToEntity(identity: Identity, contactDetails: ContactDetails): ContactDetailsJpaEntity =
        ContactDetailsJpaEntity(
            identityId = UUID.fromString(identity.id.toString()),
            email = contactDetails.email,
            phoneNumber = contactDetails.phoneNumber,
            addressLine = contactDetails.address?.line,
            addressCity = contactDetails.address?.city,
            addressState = contactDetails.address?.stateOrRegion,
            addressPostalCode = contactDetails.address?.postalCode,
            addressCountryCode = contactDetails.address?.countryCode
        )

    private fun mapAddressToDomain(entity: ContactDetailsJpaEntity): Address? {
        val line = entity.addressLine
        val city = entity.addressCity
        val postalCode = entity.addressPostalCode
        val countryCode = entity.addressCountryCode
        return if (line != null && city != null && postalCode != null && countryCode != null) {
            Address(
                line = line,
                city = city,
                stateOrRegion = entity.addressState,
                postalCode = postalCode,
                countryCode = countryCode
            )
        } else {
            null
        }
    }

}
