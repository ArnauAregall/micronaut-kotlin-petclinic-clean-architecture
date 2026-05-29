package tech.aaregall.lab.petclinic.identity.infrastructure.adapters.input.http.dto.request

import com.fasterxml.jackson.annotation.JsonProperty
import io.micronaut.serde.annotation.Serdeable
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

@Serdeable
data class UpdateIdentityContactDetailsRequest(

    @NotBlank
    @Size(max = 100, message = "is too long, max 100 characters")
    @JsonProperty("email")
    val email: String,

    @NotBlank
    @Size(max = 20, message = "is too long, max 20 characters")
    @JsonProperty("phone_number")
    val phoneNumber: String,

    @JsonProperty("address")
    val address: AddressRequest? = null

)

@Serdeable
data class AddressRequest(

    @NotBlank
    @JsonProperty("street")
    val street: String,

    @NotBlank
    @JsonProperty("city")
    val city: String,

    @NotBlank
    @JsonProperty("state")
    val state: String,

    @NotBlank
    @JsonProperty("postal_code")
    val postalCode: String,

    @NotBlank
    @JsonProperty("country")
    val country: String

)