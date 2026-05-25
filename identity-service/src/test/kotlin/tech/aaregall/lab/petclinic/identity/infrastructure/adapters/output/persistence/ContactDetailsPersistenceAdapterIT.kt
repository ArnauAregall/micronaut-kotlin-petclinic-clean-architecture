package tech.aaregall.lab.petclinic.identity.infrastructure.adapters.output.persistence

import io.micronaut.data.jdbc.runtime.JdbcOperations
import io.micronaut.test.extensions.junit5.annotation.MicronautTest
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import tech.aaregall.lab.petclinic.identity.application.ports.output.ContactDetailsOutputPort
import tech.aaregall.lab.petclinic.identity.application.ports.output.IdentityOutputPort
import tech.aaregall.lab.petclinic.identity.domain.model.Address
import tech.aaregall.lab.petclinic.identity.domain.model.ContactDetails
import tech.aaregall.lab.petclinic.identity.domain.model.Identity
import tech.aaregall.lab.petclinic.identity.domain.model.IdentityId

@MicronautTest(transactional = false)
internal class ContactDetailsPersistenceAdapterIT(
    private val identityOutputPort: IdentityOutputPort,
    private val contactDetailsOutputPort: ContactDetailsOutputPort,
    private val jdbc: JdbcOperations) {

    @AfterEach
    fun tearDown() {
        jdbc.execute { c -> c.prepareCall("truncate table contact_details").execute() }
    }

    @Nested
    inner class UpdateIdentityContactDetails {

        @Test
        fun `When Identity does not have Contact Details it should insert a new record`() {
            val identity = identityOutputPort.createIdentity(Identity(id = IdentityId.create(), firstName = "John", lastName = "Doe"))
            val contactDetails = ContactDetails(email = "john.doe@test.com", phoneNumber = "123 456 789")

            val result = contactDetailsOutputPort.updateIdentityContactDetails(identity, contactDetails)

            assertThat(result)
                .isNotNull
                .isEqualTo(contactDetails)

            jdbc.execute { conn ->
                val resultSet = conn.prepareStatement(
                    """
                        select email, phone_number, created_by
                        from contact_details
                        where identity_id = '${identity.id}'
                    """.trimIndent()
                ).executeQuery()

                resultSet.next()

                assertThat(resultSet.getString("email"))
                    .isEqualTo("john.doe@test.com")

                assertThat(resultSet.getString("phone_number"))
                    .isEqualTo("123 456 789")

                assertThat(resultSet.getString("created_by"))
                    .isEqualTo(SYSTEM_ACCOUNT_AUDIT_ID.toString())
            }
        }

        @Test
        fun `When Identity has Contact Details it should update the existing record`() {
            val identity = identityOutputPort.createIdentity(Identity(id = IdentityId.create(), firstName = "Bob", lastName = "Builder"))

            jdbc.execute { conn -> conn.prepareCall("""
                insert into contact_details(identity_id, email, phone_number)
                values ('${identity.id}', 'bob.builder@test.com', '+34 111 222 333')
            """.trimIndent()).execute() }

            val result = contactDetailsOutputPort.updateIdentityContactDetails(identity,
                ContactDetails(email = "bob.builder@company.com", phoneNumber = "+34 444 555 666")
            )

            assertThat(result)
                .isNotNull
                .extracting(ContactDetails::email, ContactDetails::phoneNumber)
                .containsExactly("bob.builder@company.com", "+34 444 555 666")

            jdbc.execute { conn ->
                val resultSet = conn.prepareStatement(
                    """
                        select count(*) as test_count
                        from contact_details
                        where 
                            identity_id = '${identity.id}' 
                            and email = 'bob.builder@company.com' 
                            and phone_number = '+34 444 555 666'
                    """.trimIndent()
                ).executeQuery()

                resultSet.next()

                assertThat(resultSet.getInt("test_count")).isEqualTo(1)
            }

        }

        @Test
        fun `Should persist address when provided`() {
            val identity = identityOutputPort.createIdentity(Identity(id = IdentityId.create(), firstName = "Alice", lastName = "Smith"))
            val address = Address(streetLine1 = "123 Main St", streetLine2 = "Apt 4", city = "Barcelona", stateProvince = "Catalonia", postalCode = "08001", country = "Spain")
            val contactDetails = ContactDetails(email = "alice@test.com", phoneNumber = "111 222 333", address = address)

            val result = contactDetailsOutputPort.updateIdentityContactDetails(identity, contactDetails)

            assertThat(result.address).isEqualTo(address)

            jdbc.execute { conn ->
                val resultSet = conn.prepareStatement(
                    """
                        select street_line_1, street_line_2, city, state_province, postal_code, country
                        from contact_details
                        where identity_id = '${identity.id}'
                    """.trimIndent()
                ).executeQuery()

                resultSet.next()

                assertThat(resultSet.getString("street_line_1")).isEqualTo("123 Main St")
                assertThat(resultSet.getString("street_line_2")).isEqualTo("Apt 4")
                assertThat(resultSet.getString("city")).isEqualTo("Barcelona")
                assertThat(resultSet.getString("state_province")).isEqualTo("Catalonia")
                assertThat(resultSet.getString("postal_code")).isEqualTo("08001")
                assertThat(resultSet.getString("country")).isEqualTo("Spain")
            }
        }

        @Test
        fun `Should update address when existing`() {
            val identity = identityOutputPort.createIdentity(Identity(id = IdentityId.create(), firstName = "Bob", lastName = "Jones"))
            val initialAddress = Address(city = "Madrid", country = "Spain")
            contactDetailsOutputPort.updateIdentityContactDetails(identity,
                ContactDetails(email = "bob@test.com", phoneNumber = "111 222 333", address = initialAddress)
            )

            val newAddress = Address(streetLine1 = "456 New Ave", city = "London", country = "UK")
            val result = contactDetailsOutputPort.updateIdentityContactDetails(identity,
                ContactDetails(email = "bob@test.com", phoneNumber = "111 222 333", address = newAddress)
            )

            assertThat(result.address).isEqualTo(newAddress)
        }

        @Test
        fun `Should clear address when null`() {
            val identity = identityOutputPort.createIdentity(Identity(id = IdentityId.create(), firstName = "Carol", lastName = "White"))
            val address = Address(city = "Paris", country = "France")
            contactDetailsOutputPort.updateIdentityContactDetails(identity,
                ContactDetails(email = "carol@test.com", phoneNumber = "111 222 333", address = address)
            )

            val result = contactDetailsOutputPort.updateIdentityContactDetails(identity,
                ContactDetails(email = "carol@test.com", phoneNumber = "111 222 333", address = null)
            )

            assertThat(result.address).isNull()

            jdbc.execute { conn ->
                val resultSet = conn.prepareStatement(
                    """
                        select city, country
                        from contact_details
                        where identity_id = '${identity.id}'
                    """.trimIndent()
                ).executeQuery()

                resultSet.next()

                assertThat(resultSet.getString("city")).isNull()
                assertThat(resultSet.getString("country")).isNull()
            }
        }

    }

}
