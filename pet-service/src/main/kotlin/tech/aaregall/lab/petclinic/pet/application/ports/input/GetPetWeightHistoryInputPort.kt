package tech.aaregall.lab.petclinic.pet.application.ports.input

import tech.aaregall.lab.petclinic.common.reactive.CollectionReactive
import tech.aaregall.lab.petclinic.pet.domain.model.PetId
import tech.aaregall.lab.petclinic.pet.domain.model.PetWeightMeasurement

fun interface GetPetWeightHistoryInputPort {

    fun getPetWeightHistory(command: GetPetWeightHistoryCommand): CollectionReactive<PetWeightMeasurement>

}

data class GetPetWeightHistoryCommand(val petId: PetId)

class GetPetWeightHistoryCommandException(message: String, cause: Throwable? = null)
    : IllegalArgumentException("Failed to get pet weight history: $message", cause)
