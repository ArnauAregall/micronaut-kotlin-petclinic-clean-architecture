package tech.aaregall.lab.petclinic.pet.infrastructure.adapters.output.persistence

import io.micronaut.data.annotation.Id
import io.micronaut.data.annotation.MappedEntity
import io.micronaut.serde.annotation.Serdeable
import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

@Serdeable
@MappedEntity("pet_weight_measurement")
internal data class PetWeightMeasurementPersistenceEntity(
    @Id
    val id: UUID,
    val petId: UUID,
    val weightKg: BigDecimal,
    val measuredOn: LocalDate
)
