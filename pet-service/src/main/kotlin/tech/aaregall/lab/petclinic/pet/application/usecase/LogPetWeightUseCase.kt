package tech.aaregall.lab.petclinic.pet.application.usecase

import tech.aaregall.lab.petclinic.common.UseCase
import tech.aaregall.lab.petclinic.common.reactive.UnitReactive
import tech.aaregall.lab.petclinic.pet.application.ports.input.LogPetWeightCommand
import tech.aaregall.lab.petclinic.pet.application.ports.input.LogPetWeightInputPort
import tech.aaregall.lab.petclinic.pet.application.ports.output.PetOutputPort
import tech.aaregall.lab.petclinic.pet.application.ports.output.PetWeightMeasurementOutputPort
import tech.aaregall.lab.petclinic.pet.domain.model.PetWeightMeasurement
import tech.aaregall.lab.petclinic.pet.domain.model.PetWeightMeasurementId

@UseCase
internal class LogPetWeightUseCase(
    private val petOutputPort: PetOutputPort,
    private val petWeightMeasurementOutputPort: PetWeightMeasurementOutputPort
) : LogPetWeightInputPort {

    override fun logPetWeight(command: LogPetWeightCommand): UnitReactive<PetWeightMeasurement> =
        UnitReactive(
            petOutputPort.loadPetById(command.petId).toMono()
                .flatMap {
                    petWeightMeasurementOutputPort.savePetWeightMeasurement(
                        PetWeightMeasurement(
                            id = PetWeightMeasurementId.create(),
                            petId = command.petId,
                            weightInKg = command.weightInKg,
                            measuredOn = command.measuredOn
                        )
                    ).toMono()
                }
        )

}
