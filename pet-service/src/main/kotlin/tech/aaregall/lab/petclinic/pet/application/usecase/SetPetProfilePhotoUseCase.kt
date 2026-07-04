package tech.aaregall.lab.petclinic.pet.application.usecase

import tech.aaregall.lab.petclinic.common.UseCase
import tech.aaregall.lab.petclinic.common.reactive.UnitReactive
import tech.aaregall.lab.petclinic.pet.application.ports.input.SetPetProfilePhotoCommand
import tech.aaregall.lab.petclinic.pet.application.ports.input.SetPetProfilePhotoInputPort
import tech.aaregall.lab.petclinic.pet.application.ports.output.PetOutputPort
import tech.aaregall.lab.petclinic.pet.application.ports.output.PetPhotoStorageOutputPort
import tech.aaregall.lab.petclinic.pet.domain.model.Pet

@UseCase
internal class SetPetProfilePhotoUseCase(
    private val petOutputPort: PetOutputPort,
    private val petPhotoStorageOutputPort: PetPhotoStorageOutputPort
) : SetPetProfilePhotoInputPort {

    override fun setPetProfilePhoto(command: SetPetProfilePhotoCommand): UnitReactive<Pet> =
        petOutputPort.loadPetById(command.petId)
            .flatMap { pet ->
                petPhotoStorageOutputPort.store(command.petId, command.photoBytes, command.contentType)
                    .map { url ->
                        pet.profilePhotoUrl = url
                        pet
                    }
                    .flatMap { petOutputPort.updatePet(it) }
            }

}
