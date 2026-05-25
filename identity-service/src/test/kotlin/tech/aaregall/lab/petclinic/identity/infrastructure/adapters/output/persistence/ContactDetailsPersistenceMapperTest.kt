package tech.aaregall.lab.petclinic.identity.infrastructure.adapters.output.persistence

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import tech.aaregall.lab.petclinic.identity.domain.model.Address
import tech.aaregall.lab.petclinic.identity.domain.model.ContactDetails
import tech.aaregall.lab.petclinic.identity.domain.model.Identity
import tech.aaregall.lab.petclinic.identity.domain.model.IdentityId
import java.util.UUID

internal class ContactDetailsPersistenceMapperTest {

    private val contactDetailsPersistenceMapper = ContactDetailsPersistenceMapper()

    @Test
    fun `Maps entity to domain`() {
        val jpaEntity = ContactDetailsJpaEntity(identityId = UUID.randomUUID(), email = "test@test.com", phoneNumber = "123 456 789")

        val domain = contactDetailsPersistenceMapper.mapToDomain(jpaEntity)

        assertThat(domain)
            .isNotNull
            .extracting("email", "phoneNumber")
            .containsExactly("test@test.com", "123 456 789")
        assertThat(domain.address).isNull()
    }

    @Test
    fun `Maps entity with address to domain`() {
        val jpaEntity = ContactDetailsJpaEntity(
            identityId = UUID.randomUUID(), email = "test@test.com", phoneNumber = "123 456 789",
            streetLine1 = "123 Main St", streetLine2 = "Apt 4", city = "Barcelona",
            stateProvince = "Catalonia", postalCode = "08001", country = "Spain"
        )

        val domain = contactDetailsPersistenceMapper.mapToDomain(jpaEntity)

        assertThat(domain.address).isNotNull
        assertThat(domain.address!!.streetLine1).isEqualTo("123 Main St")
        assertThat(domain.address!!.streetLine2).isEqualTo("Apt 4")
        assertThat(domain.address!!.city).isEqualTo("Barcelona")
        assertThat(domain.address!!.stateProvince).isEqualTo("Catalonia")
        assertThat(domain.address!!.postalCode).isEqualTo("08001")
        assertThat(domain.address!!.country).isEqualTo("Spain")
    }

    @Test
    fun `Maps domain to entity`() {
        val identity = Identity(id = IdentityId.create(), firstName = "Foo", lastName = "Bar")
        val domain = ContactDetails(email = "test@test.com", phoneNumber = "123 456 789")

        val jpaEntity = contactDetailsPersistenceMapper.mapToEntity(identity, domain)

        assertThat(jpaEntity)
            .isNotNull
            .extracting("identityId", "email", "phoneNumber")
            .containsExactly(UUID.fromString(identity.id.toString()), "test@test.com", "123 456 789")
        assertThat(jpaEntity.city).isNull()
        assertThat(jpaEntity.country).isNull()
    }

    @Test
    fun `Maps domain with address to entity`() {
        val identity = Identity(id = IdentityId.create(), firstName = "Foo", lastName = "Bar")
        val address = Address(streetLine1 = "123 Main St", city = "Barcelona", postalCode = "08001", country = "Spain")
        val domain = ContactDetails(email = "test@test.com", phoneNumber = "123 456 789", address = address)

        val jpaEntity = contactDetailsPersistenceMapper.mapToEntity(identity, domain)

        assertThat(jpaEntity.streetLine1).isEqualTo("123 Main St")
        assertThat(jpaEntity.streetLine2).isNull()
        assertThat(jpaEntity.city).isEqualTo("Barcelona")
        assertThat(jpaEntity.stateProvince).isNull()
        assertThat(jpaEntity.postalCode).isEqualTo("08001")
        assertThat(jpaEntity.country).isEqualTo("Spain")
    }

}
