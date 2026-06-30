package tech.aaregall.lab.petclinic.pet.application.usecase

import tech.aaregall.lab.petclinic.common.UseCase
import tech.aaregall.lab.petclinic.common.reactive.UnitReactive
import tech.aaregall.lab.petclinic.pet.application.ports.input.CreatePetMedicalRecordCommand
import tech.aaregall.lab.petclinic.pet.application.ports.input.CreatePetMedicalRecordCommandException
import tech.aaregall.lab.petclinic.pet.application.ports.input.CreatePetMedicalRecordInputPort
import tech.aaregall.lab.petclinic.pet.application.ports.output.PetMedicalRecordOutputPort
import tech.aaregall.lab.petclinic.pet.application.ports.output.PetOutputPort
import tech.aaregall.lab.petclinic.pet.domain.model.Pet
import tech.aaregall.lab.petclinic.pet.domain.model.PetMedicalRecord
import tech.aaregall.lab.petclinic.pet.domain.model.PetMedicalRecordId

@UseCase
internal class CreatePetMedicalRecordUseCase(
    private val petOutputPort: PetOutputPort,
    private val petMedicalRecordOutputPort: PetMedicalRecordOutputPort
) : CreatePetMedicalRecordInputPort {

    override fun createPetMedicalRecord(command: CreatePetMedicalRecordCommand): UnitReactive<PetMedicalRecord> =
        UnitReactive(
            petOutputPort.loadPetById(command.petId).toMono()
                .switchIfEmpty(
                    UnitReactive.error<Pet>(
                        CreatePetMedicalRecordCommandException("Pet with ID ${command.petId} was not found")
                    ).toMono()
                )
                .flatMap { _ ->
                    petMedicalRecordOutputPort.savePetMedicalRecord(
                        PetMedicalRecord(
                            id = PetMedicalRecordId.create(),
                            petId = command.petId,
                            date = command.date,
                            type = command.type,
                            notes = command.notes
                        )
                    ).toMono()
                }
        )

}
