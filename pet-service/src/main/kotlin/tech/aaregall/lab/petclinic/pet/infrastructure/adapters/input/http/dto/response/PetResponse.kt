package tech.aaregall.lab.petclinic.pet.infrastructure.adapters.input.http.dto.response

import com.fasterxml.jackson.annotation.JsonProperty
import io.micronaut.serde.annotation.Serdeable
import java.math.BigDecimal
import java.time.LocalDate

@Serdeable
data class PetResponse(

    @JsonProperty("id")
    val id: String,

    @JsonProperty("type")
    val type: String,

    @JsonProperty("name")
    val name: String,

    @JsonProperty("birth_date")
    val birthDate: LocalDate,

    @JsonProperty("owner")
    val petOwnerDTO: PetOwnerDTO?,

    @JsonProperty("latest_weight")
    val latestWeight: LatestWeightDTO? = null

)

@Serdeable
data class PetOwnerDTO(

    @JsonProperty("id")
    val id: String,

    @JsonProperty("first_name")
    val firstName: String? = null,

    @JsonProperty("last_name")
    val lastName: String? = null

)

@Serdeable
data class LatestWeightDTO(

    @JsonProperty("weight_kg")
    val weightInKg: BigDecimal,

    @JsonProperty("measured_on")
    val measuredOn: LocalDate

)
