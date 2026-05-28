package tech.aaregall.lab.petclinic.identity.infrastructure.adapters.input.http.dto.request

import com.fasterxml.jackson.annotation.JsonProperty
import io.micronaut.serde.annotation.Serdeable
import jakarta.validation.Valid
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

    @Valid
    @JsonProperty("address")
    val address: AddressRequest? = null

)

@Serdeable
data class AddressRequest(

    @NotBlank
    @Size(max = 255, message = "is too long, max 255 characters")
    @JsonProperty("street")
    val street: String,

    @NotBlank
    @Size(max = 255, message = "is too long, max 255 characters")
    @JsonProperty("city")
    val city: String,

    @NotBlank
    @Size(max = 255, message = "is too long, max 255 characters")
    @JsonProperty("state")
    val state: String,

    @NotBlank
    @Size(max = 50, message = "is too long, max 50 characters")
    @JsonProperty("postal_code")
    val postalCode: String,

    @NotBlank
    @Size(max = 100, message = "is too long, max 100 characters")
    @JsonProperty("country")
    val country: String

)