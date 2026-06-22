package tech.aaregall.lab.petclinic.identity.infrastructure.adapters.input.http.dto.request

import com.fasterxml.jackson.annotation.JsonProperty
import io.micronaut.serde.annotation.Serdeable
import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Pattern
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
    @Size(max = 250, message = "is too long, max 250 characters")
    @JsonProperty("line")
    val line: String,

    @NotBlank
    @Size(max = 100, message = "is too long, max 100 characters")
    @JsonProperty("city")
    val city: String,

    @Size(max = 100, message = "is too long, max 100 characters")
    @JsonProperty("state")
    val stateOrRegion: String? = null,

    @NotBlank
    @Size(max = 20, message = "is too long, max 20 characters")
    @JsonProperty("postal_code")
    val postalCode: String,

    @NotBlank
    @Pattern(regexp = "^[A-Z]{2}$", message = "must be a valid ISO 3166-1 alpha-2 country code")
    @JsonProperty("country_code")
    val countryCode: String

)
