package tech.aaregall.lab.petclinic.identity.domain.model

import org.assertj.core.api.Assertions.assertThatCode
import org.junit.jupiter.api.Test

internal class AddressTest {

    @Test
    fun `Should create Address with city and country`() {
        assertThatCode { Address(city = "Barcelona", country = "Spain") }
            .doesNotThrowAnyException()
    }

    @Test
    fun `Should create Address with all fields`() {
        assertThatCode {
            Address(
                streetLine1 = "123 Main St",
                streetLine2 = "Apt 4",
                city = "Barcelona",
                stateProvince = "Catalonia",
                postalCode = "08001",
                country = "Spain"
            )
        }.doesNotThrowAnyException()
    }

    @Test
    fun `City cannot be blank`() {
        assertThatCode { Address(city = "", country = "Spain") }
            .isInstanceOf(IllegalArgumentException::class.java)
            .hasMessage("city cannot be blank")
    }

    @Test
    fun `Country cannot be blank`() {
        assertThatCode { Address(city = "Barcelona", country = "") }
            .isInstanceOf(IllegalArgumentException::class.java)
            .hasMessage("country cannot be blank")
    }
}
