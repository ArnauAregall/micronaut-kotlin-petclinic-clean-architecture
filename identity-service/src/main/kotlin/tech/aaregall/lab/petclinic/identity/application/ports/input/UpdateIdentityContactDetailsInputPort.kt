package tech.aaregall.lab.petclinic.identity.application.ports.input

import tech.aaregall.lab.petclinic.identity.domain.model.ContactDetails
import tech.aaregall.lab.petclinic.identity.domain.model.IdentityId

fun interface UpdateIdentityContactDetailsInputPort {

    fun updateIdentityContactDetails(updateIdentityContactDetailsCommand: UpdateIdentityContactDetailsCommand): ContactDetails
}

data class UpdateIdentityContactDetailsCommand(
    val identityId: IdentityId,
    val email: String,
    val phoneNumber: String,
    val street: String? = null,
    val city: String? = null,
    val state: String? = null,
    val postalCode: String? = null,
    val country: String? = null
)