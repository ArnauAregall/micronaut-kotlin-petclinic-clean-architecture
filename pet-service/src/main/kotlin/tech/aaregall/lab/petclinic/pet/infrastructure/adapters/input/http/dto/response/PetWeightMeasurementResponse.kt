package tech.aaregall.lab.petclinic.pet.infrastructure.adapters.input.http.dto.response

import com.fasterxml.jackson.annotation.JsonProperty
import io.micronaut.serde.annotation.Serdeable
import java.math.BigDecimal
import java.time.LocalDate

@Serdeable
data class PetWeightMeasurementResponse(

    @JsonProperty("id")
    val id: String,

    @JsonProperty("weight_kg")
    val weightInKg: BigDecimal,

    @JsonProperty("measured_on")
    val measuredOn: LocalDate

)
