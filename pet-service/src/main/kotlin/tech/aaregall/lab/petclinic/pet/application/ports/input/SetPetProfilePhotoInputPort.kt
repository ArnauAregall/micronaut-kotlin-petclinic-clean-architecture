package tech.aaregall.lab.petclinic.pet.application.ports.input

import tech.aaregall.lab.petclinic.common.reactive.UnitReactive
import tech.aaregall.lab.petclinic.pet.domain.model.Pet
import tech.aaregall.lab.petclinic.pet.domain.model.PetId

fun interface SetPetProfilePhotoInputPort {

    fun setPetProfilePhoto(command: SetPetProfilePhotoCommand): UnitReactive<Pet>

}

data class SetPetProfilePhotoCommand(val petId: PetId, val photoBytes: ByteArray, val contentType: String)
