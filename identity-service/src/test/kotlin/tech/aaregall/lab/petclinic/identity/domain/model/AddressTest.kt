package tech.aaregall.lab.petclinic.identity.domain.model

import org.assertj.core.api.Assertions.assertThatCode
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

internal class AddressTest {

    @Test
    fun `Should create Address with all non-blank fields`() {
        assertThatCode { Address(street = "123 Main St", city = "Springfield", state = "IL", postalCode = "62701", country = "US") }
            .doesNotThrowAnyException()
    }

    @ParameterizedTest
    @ValueSource(strings = ["street", "city", "state", "postalCode", "country"])
    fun `Should reject blank fields`(field: String) {
        val args = mapOf("street" to "123 Main St", "city" to "Springfield", "state" to "IL", "postalCode" to "62701", "country" to "US")
            .toMutableMap().apply { this[field] = "" }

        assertThatCode { Address(street = args["street"]!!, city = args["city"]!!, state = args["state"]!!, postalCode = args["postalCode"]!!, country = args["country"]!!) }
            .isInstanceOf(IllegalArgumentException::class.java)
            .hasMessage("$field cannot be blank")
    }
}
