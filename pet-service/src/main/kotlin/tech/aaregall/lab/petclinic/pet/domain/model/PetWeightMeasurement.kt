package tech.aaregall.lab.petclinic.pet.domain.model

import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

data class PetWeightMeasurementId(private val value: UUID) {
    companion object {
        fun create() = PetWeightMeasurementId(UUID.randomUUID())

        fun of(uuid: UUID) = PetWeightMeasurementId(uuid)

        fun of(string: String) = of(UUID.fromString(string))
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as PetWeightMeasurementId

        return value == other.value
    }

    override fun toString() = value.toString()

    override fun hashCode() = value.hashCode()
}

data class PetWeightMeasurement(
    val id: PetWeightMeasurementId,
    val petId: PetId,
    val weightInKg: BigDecimal,
    val measuredOn: LocalDate
) {
    init {
        require(weightInKg > BigDecimal.ZERO) { "weightInKg must be greater than zero" }
        require(!measuredOn.isAfter(LocalDate.now())) { "measuredOn cannot be a future date" }
    }
}
