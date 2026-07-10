package tech.aaregall.lab.petclinic.pet.infrastructure.adapters.input.http.dto.request

import com.fasterxml.jackson.annotation.JsonProperty
import io.micronaut.serde.annotation.Serdeable
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Positive
import jakarta.validation.constraints.PastOrPresent
import java.math.BigDecimal
import java.time.LocalDate

@Serdeable
data class LogPetWeightRequest(

    @NotNull
    @Positive
    @JsonProperty("weight_kg")
    val weightInKg: BigDecimal?,

    @NotNull
    @PastOrPresent
    @JsonProperty("measured_on")
    val measuredOn: LocalDate?

)
