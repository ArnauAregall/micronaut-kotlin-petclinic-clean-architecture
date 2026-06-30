package tech.aaregall.lab.petclinic.pet.application.ports.input

import tech.aaregall.lab.petclinic.common.reactive.UnitReactive
import tech.aaregall.lab.petclinic.pet.domain.model.PetId
import tech.aaregall.lab.petclinic.pet.domain.model.PetMedicalRecord
import tech.aaregall.lab.petclinic.pet.domain.model.PetMedicalRecordType
import java.time.LocalDate

fun interface CreatePetMedicalRecordInputPort {

    fun createPetMedicalRecord(command: CreatePetMedicalRecordCommand): UnitReactive<PetMedicalRecord>

}

data class CreatePetMedicalRecordCommand(
    val petId: PetId,
    val date: LocalDate,
    val type: PetMedicalRecordType,
    val notes: String
)

class CreatePetMedicalRecordCommandException(message: String, cause: Throwable? = null) :
    IllegalArgumentException("Failed to create PetMedicalRecord: $message", cause)
