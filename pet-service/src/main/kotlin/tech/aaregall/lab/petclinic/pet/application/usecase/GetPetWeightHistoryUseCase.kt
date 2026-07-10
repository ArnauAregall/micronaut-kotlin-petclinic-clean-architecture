package tech.aaregall.lab.petclinic.pet.application.usecase

import tech.aaregall.lab.petclinic.common.UseCase
import tech.aaregall.lab.petclinic.common.reactive.CollectionReactive
import tech.aaregall.lab.petclinic.pet.application.ports.input.GetPetWeightHistoryCommand
import tech.aaregall.lab.petclinic.pet.application.ports.input.GetPetWeightHistoryInputPort
import tech.aaregall.lab.petclinic.pet.application.ports.output.PetOutputPort
import tech.aaregall.lab.petclinic.pet.application.ports.output.PetWeightMeasurementOutputPort
import tech.aaregall.lab.petclinic.pet.domain.model.PetWeightMeasurement

@UseCase
internal class GetPetWeightHistoryUseCase(
    private val petOutputPort: PetOutputPort,
    private val petWeightMeasurementOutputPort: PetWeightMeasurementOutputPort
) : GetPetWeightHistoryInputPort {

    override fun getPetWeightHistory(command: GetPetWeightHistoryCommand): CollectionReactive<PetWeightMeasurement> =
        CollectionReactive(
            petOutputPort.loadPetById(command.petId).toMono()
                .flatMapMany {
                    petWeightMeasurementOutputPort.findPetWeightMeasurementsByPetId(command.petId).toFlux()
                }
        )

}
