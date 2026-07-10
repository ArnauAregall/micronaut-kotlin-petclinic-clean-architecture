package tech.aaregall.lab.petclinic.pet.application.ports.input

import tech.aaregall.lab.petclinic.common.reactive.UnitReactive
import tech.aaregall.lab.petclinic.pet.domain.model.PetWeightMeasurement
import tech.aaregall.lab.petclinic.pet.domain.model.PetId
import java.math.BigDecimal
import java.time.LocalDate

fun interface LogPetWeightInputPort {

    fun logPetWeight(command: LogPetWeightCommand): UnitReactive<PetWeightMeasurement>

}

data class LogPetWeightCommand(val petId: PetId, val weightInKg: BigDecimal, val measuredOn: LocalDate)

class LogPetWeightCommandException(message: String, cause: Throwable? = null)
    : IllegalArgumentException("Failed to log pet weight: $message", cause)
