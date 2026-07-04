package tech.aaregall.lab.petclinic.pet.application.ports.input

import tech.aaregall.lab.petclinic.common.reactive.UnitReactive
import tech.aaregall.lab.petclinic.pet.domain.model.PetId

fun interface RemovePetProfilePhotoInputPort {

    fun removePetProfilePhoto(command: RemovePetProfilePhotoCommand): UnitReactive<Unit>

}

data class RemovePetProfilePhotoCommand(val petId: PetId)
