package tech.aaregall.lab.petclinic.pet.application.ports.input

import tech.aaregall.lab.petclinic.common.reactive.CollectionReactive
import tech.aaregall.lab.petclinic.pet.domain.model.PetId
import tech.aaregall.lab.petclinic.pet.domain.model.PetMedicalRecord
import java.time.LocalDate

fun interface SearchPetMedicalRecordsInputPort {

    fun searchPetMedicalRecords(command: SearchPetMedicalRecordsCommand): CollectionReactive<PetMedicalRecord>

}

data class SearchPetMedicalRecordsCommand(
    val petId: PetId,
    val from: LocalDate? = null,
    val to: LocalDate? = null
)
