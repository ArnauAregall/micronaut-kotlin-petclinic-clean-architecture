package tech.aaregall.lab.petclinic.pet.application.ports.output

import tech.aaregall.lab.petclinic.common.reactive.UnitReactive
import tech.aaregall.lab.petclinic.pet.domain.model.PetId

interface PetPhotoStorageOutputPort {

    fun store(petId: PetId, photoBytes: ByteArray, contentType: String): UnitReactive<String>

    fun remove(petId: PetId): UnitReactive<Unit>

}
