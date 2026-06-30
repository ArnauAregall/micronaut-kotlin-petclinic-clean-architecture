package tech.aaregall.lab.petclinic.pet.infrastructure.adapters.output.persistence

import io.micronaut.data.annotation.Id
import io.micronaut.data.annotation.MappedEntity
import io.micronaut.serde.annotation.Serdeable
import java.time.LocalDate
import java.util.UUID

@Serdeable
@MappedEntity("pet_medical_records")
internal data class PetMedicalRecordPersistenceEntity(
    @Id
    val id: UUID,
    val petId: UUID,
    val recordDate: LocalDate,
    val type: String,
    val notes: String
)
