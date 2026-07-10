package tech.aaregall.lab.petclinic.pet.infrastructure.adapters.input.http.mapper

import jakarta.inject.Singleton
import tech.aaregall.lab.petclinic.pet.domain.model.PetWeightMeasurement
import tech.aaregall.lab.petclinic.pet.infrastructure.adapters.input.http.dto.response.PetWeightMeasurementResponse

@Singleton
class PetWeightHttpMapper {

    fun mapToResponse(measurement: PetWeightMeasurement): PetWeightMeasurementResponse =
        PetWeightMeasurementResponse(
            id = measurement.id.toString(),
            weightInKg = measurement.weightInKg,
            measuredOn = measurement.measuredOn
        )

}
