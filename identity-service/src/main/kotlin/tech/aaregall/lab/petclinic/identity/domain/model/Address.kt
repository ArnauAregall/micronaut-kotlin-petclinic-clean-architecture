package tech.aaregall.lab.petclinic.identity.domain.model

import java.util.Locale

data class Address(
    val line: String,
    val city: String,
    val stateOrRegion: String? = null,
    val postalCode: String,
    val countryCode: String
) {
    init {
        require(line.isNotBlank()) { "line cannot be blank" }
        require(city.isNotBlank()) { "city cannot be blank" }
        require(postalCode.isNotBlank()) { "postalCode cannot be blank" }
        require(countryCode.isNotBlank()) { "countryCode cannot be blank" }
        require(isValidCountryCode(countryCode)) {
            "countryCode must be a valid ISO 3166-1 alpha-2 code"
        }
    }

    private companion object {
        private val ISO_COUNTRIES: Set<String> = Locale.getISOCountries().toSet()

        fun isValidCountryCode(countryCode: String): Boolean =
            countryCode.length == 2 &&
                countryCode.all { it in 'A'..'Z' } &&
                ISO_COUNTRIES.contains(countryCode)
    }
}
