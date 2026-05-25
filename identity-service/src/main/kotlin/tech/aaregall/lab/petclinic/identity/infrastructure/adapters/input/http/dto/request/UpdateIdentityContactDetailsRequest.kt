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

    @JsonProperty("street_line_1")
    val streetLine1: String? = null,

    @JsonProperty("street_line_2")
    val streetLine2: String? = null,

    @NotBlank
    @JsonProperty("city")
    val city: String,

    @JsonProperty("state_province")
    val stateProvince: String? = null,

    @JsonProperty("postal_code")
    val postalCode: String? = null,

    @NotBlank
    @JsonProperty("country")
    val country: String
)
