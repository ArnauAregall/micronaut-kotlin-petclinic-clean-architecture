package tech.aaregall.lab.petclinic.pet.infrastructure.adapters.input.http.dto.response

import com.fasterxml.jackson.annotation.JsonProperty
import io.micronaut.serde.annotation.Serdeable
import java.time.LocalDate

@Serdeable
data class PetMedicalRecordResponse(

    @JsonProperty("id")
    val id: String,

    @JsonProperty("date")
    val date: LocalDate,

    @JsonProperty("type")
    val type: String,

    @JsonProperty("notes")
    val notes: String

)
