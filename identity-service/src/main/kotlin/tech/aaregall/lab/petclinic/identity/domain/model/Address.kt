package tech.aaregall.lab.petclinic.identity.domain.model

data class Address(
    val street: String,
    val city: String,
    val state: String,
    val postalCode: String,
    val country: String
) {
    init {
        require(street.isNotBlank()) { "street cannot be blank" }
        require(city.isNotBlank()) { "city cannot be blank" }
        require(state.isNotBlank()) { "state cannot be blank" }
        require(postalCode.isNotBlank()) { "postalCode cannot be blank" }
        require(country.isNotBlank()) { "country cannot be blank" }
    }
}
