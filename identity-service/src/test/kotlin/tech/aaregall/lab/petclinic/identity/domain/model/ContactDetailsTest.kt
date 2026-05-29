package tech.aaregall.lab.petclinic.identity.domain.model

import org.assertj.core.api.Assertions.assertThatCode
import org.junit.jupiter.api.Test

internal class ContactDetailsTest {

    @Test
    fun `Should create ContactDetails with not blank email and phone number`() {
        assertThatCode { ContactDetails(email = "test@test.com", phoneNumber = "123 456 789") }
            .doesNotThrowAnyException()
    }

    @Test
    fun `Should create ContactDetails with address`() {
        assertThatCode {
            ContactDetails(
                email = "test@test.com", phoneNumber = "123 456 789",
                address = Address(street = "123 Main St", city = "Springfield", state = "IL", postalCode = "62701", country = "US")
            )
        }.doesNotThrowAnyException()
    }

    @Test
    fun `Should create ContactDetails without address`() {
        assertThatCode { ContactDetails(email = "test@test.com", phoneNumber = "123 456 789", address = null) }
            .doesNotThrowAnyException()
    }

    @Test
    fun `Address with blank street should fail`() {
        assertThatCode {
            ContactDetails(
                email = "test@test.com", phoneNumber = "123 456 789",
                address = Address(street = "", city = "Springfield", state = "IL", postalCode = "62701", country = "US")
            )
        }
            .isInstanceOf(IllegalArgumentException::class.java)
            .hasMessage("street cannot be blank")
    }

    @Test
    fun `Address with blank city should fail`() {
        assertThatCode {
            ContactDetails(
                email = "test@test.com", phoneNumber = "123 456 789",
                address = Address(street = "123 Main St", city = "", state = "IL", postalCode = "62701", country = "US")
            )
        }
            .isInstanceOf(IllegalArgumentException::class.java)
            .hasMessage("city cannot be blank")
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