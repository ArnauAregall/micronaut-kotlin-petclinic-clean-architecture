package tech.aaregall.lab.petclinic.identity.domain.model

import org.assertj.core.api.Assertions.assertThatCode
import org.junit.jupiter.api.Test

internal class AddressTest {

    @Test
    fun `Should create Address with all fields`() {
        assertThatCode {
            Address(
                line = "221B Baker Street",
                city = "London",
                stateOrRegion = "Greater London",
                postalCode = "NW1 6XE",
                countryCode = "GB"
            )
        }.doesNotThrowAnyException()
    }

    @Test
    fun `Line cannot be blank`() {
        assertThatCode {
            Address(line = "", city = "London", postalCode = "NW1 6XE", countryCode = "GB")
        }
            .isInstanceOf(IllegalArgumentException::class.java)
            .hasMessage("line cannot be blank")
    }

    @Test
    fun `City cannot be blank`() {
        assertThatCode {
            Address(line = "221B Baker Street", city = "", postalCode = "NW1 6XE", countryCode = "GB")
        }
            .isInstanceOf(IllegalArgumentException::class.java)
            .hasMessage("city cannot be blank")
    }

    @Test
    fun `Postal code cannot be blank`() {
        assertThatCode {
            Address(line = "221B Baker Street", city = "London", postalCode = "", countryCode = "GB")
        }
            .isInstanceOf(IllegalArgumentException::class.java)
            .hasMessage("postalCode cannot be blank")
    }

    @Test
    fun `Country code cannot be blank`() {
        assertThatCode {
            Address(line = "221B Baker Street", city = "London", postalCode = "NW1 6XE", countryCode = "")
        }
            .isInstanceOf(IllegalArgumentException::class.java)
            .hasMessage("countryCode cannot be blank")
    }

    @Test
    fun `Country code must be a valid ISO 3166-1 alpha-2 code`() {
        assertThatCode {
            Address(line = "221B Baker Street", city = "London", postalCode = "NW1 6XE", countryCode = "XX")
        }
            .isInstanceOf(IllegalArgumentException::class.java)
            .hasMessage("countryCode must be a valid ISO 3166-1 alpha-2 code")
    }

    @Test
    fun `Country code must be two uppercase letters`() {
        assertThatCode {
            Address(line = "221B Baker Street", city = "London", postalCode = "NW1 6XE", countryCode = "gb")
        }
            .isInstanceOf(IllegalArgumentException::class.java)
            .hasMessage("countryCode must be a valid ISO 3166-1 alpha-2 code")
    }

    @Test
    fun `Should create Address when state or region is omitted`() {
        assertThatCode {
            Address(line = "1 Hacker Way", city = "Menlo Park", postalCode = "94025", countryCode = "US")
        }.doesNotThrowAnyException()
    }
}
