package tech.aaregall.lab.petclinic.pet.infrastructure.adapters.input.http.dto.request

import com.fasterxml.jackson.annotation.JsonProperty
import io.micronaut.serde.annotation.Serdeable
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import java.time.LocalDate

@Serdeable
data class CreatePetMedicalRecordRequest(

    @NotNull
    @JsonProperty("date")
    val date: LocalDate?,

    @NotBlank
    @JsonProperty("type")
    val type: String?,

    @NotBlank
    @JsonProperty("notes")
    val notes: String?

)
