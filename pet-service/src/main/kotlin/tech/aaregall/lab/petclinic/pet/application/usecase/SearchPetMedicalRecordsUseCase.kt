package tech.aaregall.lab.petclinic.pet.application.usecase

import tech.aaregall.lab.petclinic.common.UseCase
import tech.aaregall.lab.petclinic.common.reactive.CollectionReactive
import tech.aaregall.lab.petclinic.pet.application.ports.input.SearchPetMedicalRecordsCommand
import tech.aaregall.lab.petclinic.pet.application.ports.input.SearchPetMedicalRecordsInputPort
import tech.aaregall.lab.petclinic.pet.application.ports.output.PetMedicalRecordOutputPort
import tech.aaregall.lab.petclinic.pet.domain.model.PetMedicalRecord

@UseCase
internal class SearchPetMedicalRecordsUseCase(
    private val petMedicalRecordOutputPort: PetMedicalRecordOutputPort
) : SearchPetMedicalRecordsInputPort {

    override fun searchPetMedicalRecords(command: SearchPetMedicalRecordsCommand): CollectionReactive<PetMedicalRecord> {
        if (command.from != null && command.to != null && command.from.isAfter(command.to)) {
            throw IllegalArgumentException("'from' date (${command.from}) must not be after 'to' date (${command.to})")
        }
        return petMedicalRecordOutputPort.findPetMedicalRecords(command.petId, command.from, command.to)
    }

}
