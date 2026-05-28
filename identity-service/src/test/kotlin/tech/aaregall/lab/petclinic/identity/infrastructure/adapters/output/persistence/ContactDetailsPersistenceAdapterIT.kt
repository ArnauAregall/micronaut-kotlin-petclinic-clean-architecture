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
        fun `When Identity does not have Contact Details it should insert a new record with address`() {
            val identity = identityOutputPort.createIdentity(Identity(id = IdentityId.create(), firstName = "Jane", lastName = "Doe"))
            val address = Address(street = "123 Main St", city = "Springfield", state = "IL", postalCode = "62701", country = "US")
            val contactDetails = ContactDetails(email = "jane.doe@test.com", phoneNumber = "987 654 321", address = address)

            val result = contactDetailsOutputPort.updateIdentityContactDetails(identity, contactDetails)

            assertThat(result)
                .isNotNull
                .isEqualTo(contactDetails)

            jdbc.execute { conn ->
                val resultSet = conn.prepareStatement(
                    """
                        select street, city, state, postal_code, country
                        from contact_details
                        where identity_id = '${identity.id}'
                    """.trimIndent()
                ).executeQuery()

                resultSet.next()

                assertThat(resultSet.getString("street")).isEqualTo("123 Main St")
                assertThat(resultSet.getString("city")).isEqualTo("Springfield")
                assertThat(resultSet.getString("state")).isEqualTo("IL")
                assertThat(resultSet.getString("postal_code")).isEqualTo("62701")
                assertThat(resultSet.getString("country")).isEqualTo("US")
            }
        }

        @Test
        fun `When Identity has Contact Details with address it should clear address when updated without address`() {
            val identity = identityOutputPort.createIdentity(Identity(id = IdentityId.create(), firstName = "Alice", lastName = "Smith"))
            val address = Address(street = "456 Oak Ave", city = "Portland", state = "OR", postalCode = "97201", country = "US")
            contactDetailsOutputPort.updateIdentityContactDetails(identity, ContactDetails(email = "alice@test.com", phoneNumber = "111 222 333", address = address))

            val result = contactDetailsOutputPort.updateIdentityContactDetails(identity, ContactDetails(email = "alice@test.com", phoneNumber = "111 222 333", address = null))

            assertThat(result.address).isNull()

            jdbc.execute { conn ->
                val resultSet = conn.prepareStatement(
                    """
                        select street, city, state, postal_code, country
                        from contact_details
                        where identity_id = '${identity.id}'
                    """.trimIndent()
                ).executeQuery()

                resultSet.next()

                assertThat(resultSet.getString("street")).isNull()
                assertThat(resultSet.getString("city")).isNull()
                assertThat(resultSet.getString("state")).isNull()
                assertThat(resultSet.getString("postal_code")).isNull()
                assertThat(resultSet.getString("country")).isNull()
            }
        }

    }

}