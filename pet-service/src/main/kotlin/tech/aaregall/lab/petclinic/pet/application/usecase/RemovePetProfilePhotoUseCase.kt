package tech.aaregall.lab.petclinic.pet.application.usecase

import tech.aaregall.lab.petclinic.common.UseCase
import tech.aaregall.lab.petclinic.common.reactive.UnitReactive
import tech.aaregall.lab.petclinic.pet.application.ports.input.RemovePetProfilePhotoCommand
import tech.aaregall.lab.petclinic.pet.application.ports.input.RemovePetProfilePhotoInputPort
import tech.aaregall.lab.petclinic.pet.application.ports.output.PetOutputPort
import tech.aaregall.lab.petclinic.pet.application.ports.output.PetPhotoStorageOutputPort

@UseCase
internal class RemovePetProfilePhotoUseCase(
    private val petOutputPort: PetOutputPort,
    private val petPhotoStorageOutputPort: PetPhotoStorageOutputPort
) : RemovePetProfilePhotoInputPort {

    override fun removePetProfilePhoto(command: RemovePetProfilePhotoCommand): UnitReactive<Unit> =
        petOutputPort.loadPetById(command.petId)
            .flatMap { pet ->
                petPhotoStorageOutputPort.remove(command.petId)
                    .flatMap {
                        pet.profilePhotoUrl = null
                        petOutputPort.updatePet(pet).map { Unit }
                    }
            }

}
