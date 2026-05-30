package tech.aaregall.lab.petclinic.identity.domain.model

import org.assertj.core.api.Assertions.assertThatCode
import org.junit.jupiter.api.Test

internal class AddressTest {

    @Test
    fun `Should create Address with all fields`() {
        assertThatCode { Address(street = "123 Main St", city = "Barcelona", state = "Catalonia", postalCode = "08001", country = "Spain") }
            .doesNotThrowAnyException()
    }

    @Test
    fun `Should create Address with only required fields`() {
        assertThatCode { Address(street = "10 Downing St", city = "London", country = "United Kingdom") }
            .doesNotThrowAnyException()
    }

    @Test
    fun `Street cannot be blank`() {
        assertThatCode { Address(street = "", city = "London", country = "UK") }
            .isInstanceOf(IllegalArgumentException::class.java)
            .hasMessage("street cannot be blank")
    }

    @Test
    fun `City cannot be blank`() {
        assertThatCode { Address(street = "123 Main St", city = "", country = "UK") }
            .isInstanceOf(IllegalArgumentException::class.java)
            .hasMessage("city cannot be blank")
    }

    @Test
    fun `Country cannot be blank`() {
        assertThatCode { Address(street = "123 Main St", city = "London", country = "") }
            .isInstanceOf(IllegalArgumentException::class.java)
            .hasMessage("country cannot be blank")
    }
}
