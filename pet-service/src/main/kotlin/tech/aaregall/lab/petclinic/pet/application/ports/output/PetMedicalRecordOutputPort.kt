package tech.aaregall.lab.petclinic.pet.application.ports.output

import tech.aaregall.lab.petclinic.common.reactive.CollectionReactive
import tech.aaregall.lab.petclinic.common.reactive.UnitReactive
import tech.aaregall.lab.petclinic.pet.domain.model.PetId
import tech.aaregall.lab.petclinic.pet.domain.model.PetMedicalRecord
import java.time.LocalDate

interface PetMedicalRecordOutputPort {

    fun savePetMedicalRecord(record: PetMedicalRecord): UnitReactive<PetMedicalRecord>

    fun findPetMedicalRecords(petId: PetId, from: LocalDate? = null, to: LocalDate? = null): CollectionReactive<PetMedicalRecord>

}
