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
        fun `When Identity does not have Contact Details it should insert a new record with an address`() {
            val identity = identityOutputPort.createIdentity(Identity(id = IdentityId.create(), firstName = "Jane", lastName = "Doe"))
            val contactDetails = ContactDetails(
                email = "jane.doe@test.com", phoneNumber = "123 456 789",
                address = Address(
                    line = "221B Baker Street", city = "London", stateOrRegion = "Greater London",
                    postalCode = "NW1 6XE", countryCode = "GB"
                )
            )

            val result = contactDetailsOutputPort.updateIdentityContactDetails(identity, contactDetails)

            assertThat(result)
                .isNotNull
                .isEqualTo(contactDetails)

            jdbc.execute { conn ->
                val resultSet = conn.prepareStatement(
                    """
                        select address_line, address_city, address_state, address_postal_code, address_country_code
                        from contact_details
                        where identity_id = '${identity.id}'
                    """.trimIndent()
                ).executeQuery()

                resultSet.next()

                assertThat(resultSet.getString("address_line")).isEqualTo("221B Baker Street")
                assertThat(resultSet.getString("address_city")).isEqualTo("London")
                assertThat(resultSet.getString("address_state")).isEqualTo("Greater London")
                assertThat(resultSet.getString("address_postal_code")).isEqualTo("NW1 6XE")
                assertThat(resultSet.getString("address_country_code")).isEqualTo("GB")
            }
        }

        @Test
        fun `When Identity has Contact Details with an address it should update the existing address`() {
            val identity = identityOutputPort.createIdentity(Identity(id = IdentityId.create(), firstName = "Bob", lastName = "Builder"))

            jdbc.execute { conn -> conn.prepareCall("""
                insert into contact_details(identity_id, email, phone_number, address_line, address_city, address_state, address_postal_code, address_country_code)
                values ('${identity.id}', 'bob.builder@test.com', '+34 111 222 333', '1 Old Street', 'Manchester', 'Greater Manchester', 'M1 1AA', 'GB')
            """.trimIndent()).execute() }

            val result = contactDetailsOutputPort.updateIdentityContactDetails(identity,
                ContactDetails(
                    email = "bob.builder@test.com", phoneNumber = "+34 111 222 333",
                    address = Address(line = "1 Hacker Way", city = "Menlo Park", postalCode = "94025", countryCode = "US")
                )
            )

            assertThat(result.address)
                .isEqualTo(Address(line = "1 Hacker Way", city = "Menlo Park", postalCode = "94025", countryCode = "US"))

            jdbc.execute { conn ->
                val resultSet = conn.prepareStatement(
                    """
                        select address_line, address_city, address_state, address_postal_code, address_country_code
                        from contact_details
                        where identity_id = '${identity.id}'
                    """.trimIndent()
                ).executeQuery()

                resultSet.next()

                assertThat(resultSet.getString("address_line")).isEqualTo("1 Hacker Way")
                assertThat(resultSet.getString("address_city")).isEqualTo("Menlo Park")
                assertThat(resultSet.getString("address_state")).isNull()
                assertThat(resultSet.getString("address_postal_code")).isEqualTo("94025")
                assertThat(resultSet.getString("address_country_code")).isEqualTo("US")
            }
        }

        @Test
        fun `When Identity has Contact Details with an address it should remove the address setting the columns to NULL`() {
            val identity = identityOutputPort.createIdentity(Identity(id = IdentityId.create(), firstName = "Alice", lastName = "Wonder"))

            jdbc.execute { conn -> conn.prepareCall("""
                insert into contact_details(identity_id, email, phone_number, address_line, address_city, address_state, address_postal_code, address_country_code)
                values ('${identity.id}', 'alice.wonder@test.com', '+34 999 888 777', '1 Old Street', 'Manchester', 'Greater Manchester', 'M1 1AA', 'GB')
            """.trimIndent()).execute() }

            val result = contactDetailsOutputPort.updateIdentityContactDetails(identity,
                ContactDetails(email = "alice.wonder@test.com", phoneNumber = "+34 999 888 777")
            )

            assertThat(result.address).isNull()

            jdbc.execute { conn ->
                val resultSet = conn.prepareStatement(
                    """
                        select email, phone_number, address_line, address_city, address_state, address_postal_code, address_country_code
                        from contact_details
                        where identity_id = '${identity.id}'
                    """.trimIndent()
                ).executeQuery()

                resultSet.next()

                assertThat(resultSet.getString("email")).isEqualTo("alice.wonder@test.com")
                assertThat(resultSet.getString("phone_number")).isEqualTo("+34 999 888 777")
                assertThat(resultSet.getString("address_line")).isNull()
                assertThat(resultSet.getString("address_city")).isNull()
                assertThat(resultSet.getString("address_state")).isNull()
                assertThat(resultSet.getString("address_postal_code")).isNull()
                assertThat(resultSet.getString("address_country_code")).isNull()
            }
        }

    }

}