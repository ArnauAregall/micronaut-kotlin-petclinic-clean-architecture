package tech.aaregall.lab.petclinic.pet.infrastructure.adapters.output.persistence

import jakarta.inject.Singleton
import tech.aaregall.lab.petclinic.pet.domain.model.PetId
import tech.aaregall.lab.petclinic.pet.domain.model.PetWeightMeasurement
import tech.aaregall.lab.petclinic.pet.domain.model.PetWeightMeasurementId
import java.util.UUID

@Singleton
internal class PetWeightMeasurementPersistenceMapper {

    fun mapToDomain(entity: PetWeightMeasurementPersistenceEntity): PetWeightMeasurement =
        PetWeightMeasurement(
            id = PetWeightMeasurementId.of(entity.id),
            petId = PetId.of(entity.petId),
            weightInKg = entity.weightKg,
            measuredOn = entity.measuredOn
        )

    fun mapToEntity(measurement: PetWeightMeasurement): PetWeightMeasurementPersistenceEntity =
        PetWeightMeasurementPersistenceEntity(
            id = UUID.fromString(measurement.id.toString()),
            petId = UUID.fromString(measurement.petId.toString()),
            weightKg = measurement.weightInKg,
            measuredOn = measurement.measuredOn
        )

}
