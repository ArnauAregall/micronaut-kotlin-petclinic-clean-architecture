package tech.aaregall.lab.petclinic.pet.domain.model

import java.time.LocalDate
import java.util.UUID

data class PetMedicalRecordId(private val value: UUID) {
    companion object {
        fun create() = PetMedicalRecordId(UUID.randomUUID())

        fun of(uuid: UUID) = PetMedicalRecordId(uuid)

        fun of(string: String) = of(UUID.fromString(string))
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as PetMedicalRecordId

        return value == other.value
    }

    override fun toString() = value.toString()

    override fun hashCode() = value.hashCode()
}

enum class PetMedicalRecordType {
    VACCINATION, DIAGNOSIS, TREATMENT
}

data class PetMedicalRecord(
    val id: PetMedicalRecordId,
    val petId: PetId,
    val date: LocalDate,
    val type: PetMedicalRecordType,
    val notes: String
)
