package tech.aaregall.lab.petclinic.pet.application.ports.output

import tech.aaregall.lab.petclinic.common.reactive.CollectionReactive
import tech.aaregall.lab.petclinic.common.reactive.UnitReactive
import tech.aaregall.lab.petclinic.pet.domain.model.PetId
import tech.aaregall.lab.petclinic.pet.domain.model.PetWeightMeasurement

interface PetWeightMeasurementOutputPort {

    fun savePetWeightMeasurement(measurement: PetWeightMeasurement): UnitReactive<PetWeightMeasurement>

    fun findPetWeightMeasurementsByPetId(petId: PetId): CollectionReactive<PetWeightMeasurement>

}
