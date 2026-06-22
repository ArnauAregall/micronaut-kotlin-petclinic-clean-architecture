package tech.aaregall.lab.petclinic.identity.domain.model

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatCode
import org.junit.jupiter.api.Test

internal class ContactDetailsTest {

    @Test
    fun `Should create ContactDetails with not blank email and phone number`() {
        assertThatCode { ContactDetails(email = "test@test.com", phoneNumber = "123 456 789") }
            .doesNotThrowAnyException()
    }

    @Test
    fun `Should create ContactDetails without an address`() {
        val contactDetails = ContactDetails(email = "test@test.com", phoneNumber = "123 456 789")

        assertThat(contactDetails.address).isNull()
    }

    @Test
    fun `Should create ContactDetails with an address`() {
        val address = Address(
            line = "221B Baker Street", city = "London",
            postalCode = "NW1 6XE", countryCode = "GB"
        )

        val contactDetails = ContactDetails(email = "test@test.com", phoneNumber = "123 456 789", address = address)

        assertThat(contactDetails.address).isEqualTo(address)
    }

    @Test
    fun `Email cannot be blank`() {
        assertThatCode { ContactDetails(email = "", phoneNumber = "123 456 789") }
            .isInstanceOf(IllegalArgumentException::class.java)
            .hasMessage("email cannot be blank")
    }

    @Test
    fun `Phone number cannot be blank`() {
        assertThatCode { ContactDetails(email = "test@test.com", phoneNumber = "") }
            .isInstanceOf(IllegalArgumentException::class.java)
            .hasMessage("phoneNumber cannot be blank")
    }
}