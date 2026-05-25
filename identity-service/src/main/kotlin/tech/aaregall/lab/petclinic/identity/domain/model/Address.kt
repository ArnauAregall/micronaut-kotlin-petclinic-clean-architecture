package tech.aaregall.lab.petclinic.identity.domain.model

data class Address(
    val streetLine1: String? = null,
    val streetLine2: String? = null,
    val city: String,
    val stateProvince: String? = null,
    val postalCode: String? = null,
    val country: String
) {
    init {
        require(city.isNotBlank()) { "city cannot be blank" }
        require(country.isNotBlank()) { "country cannot be blank" }
    }
}
