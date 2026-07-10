package tech.aaregall.lab.petclinic.pet.infrastructure.adapters.output.persistence

import jakarta.inject.Singleton
import tech.aaregall.lab.petclinic.common.reactive.CollectionReactive
import tech.aaregall.lab.petclinic.common.reactive.UnitReactive
import tech.aaregall.lab.petclinic.pet.application.ports.output.PetWeightMeasurementOutputPort
import tech.aaregall.lab.petclinic.pet.domain.model.PetId
import tech.aaregall.lab.petclinic.pet.domain.model.PetWeightMeasurement
import java.util.UUID

@Singleton
internal class PetWeightMeasurementPersistenceAdapter(
    private val repository: PetWeightMeasurementR2dbcRepository,
    private val mapper: PetWeightMeasurementPersistenceMapper
) : PetWeightMeasurementOutputPort {

    override fun savePetWeightMeasurement(measurement: PetWeightMeasurement): UnitReactive<PetWeightMeasurement> =
        UnitReactive(
            repository.save(mapper.mapToEntity(measurement))
                .map(mapper::mapToDomain)
        )

    override fun findPetWeightMeasurementsByPetId(petId: PetId): CollectionReactive<PetWeightMeasurement> =
        CollectionReactive(
            repository.findByPetIdOrderByMeasuredOnAsc(UUID.fromString(petId.toString()))
                .map(mapper::mapToDomain)
        )

}
