package tech.aaregall.lab.petclinic.identity.domain.model

data class ContactDetails(
    val email: String, val phoneNumber: String, val address: Address? = null
) {
    init {
        require(email.isNotBlank()) { "email cannot be blank" }
        require(phoneNumber.isNotBlank()) { "phoneNumber cannot be blank" }
    }
}