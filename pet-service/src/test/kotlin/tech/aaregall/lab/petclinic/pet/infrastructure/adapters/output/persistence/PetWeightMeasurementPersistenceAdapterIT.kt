package tech.aaregall.lab.petclinic.pet.infrastructure.adapters.output.persistence

import io.micronaut.data.r2dbc.operations.R2dbcOperations
import io.micronaut.test.extensions.junit5.annotation.MicronautTest
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import reactor.core.publisher.Mono
import tech.aaregall.lab.petclinic.pet.domain.model.PetId
import tech.aaregall.lab.petclinic.pet.domain.model.PetWeightMeasurement
import tech.aaregall.lab.petclinic.pet.domain.model.PetWeightMeasurementId
import tech.aaregall.lab.petclinic.testresources.flyway.CleanDatabase
import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

@MicronautTest(transactional = false)
@CleanDatabase
internal class PetWeightMeasurementPersistenceAdapterIT(
    private val adapter: PetWeightMeasurementPersistenceAdapter,
    private val r2dbc: R2dbcOperations
) {

    private fun insertPet(petId: UUID) {
        Mono.from(
            r2dbc.withTransaction { status ->
                Mono.from(
                    status.connection.createStatement(
                        "INSERT INTO pet (id, type, name, birth_date) VALUES ('$petId', 'DOG', 'Fido', '2020-01-01')"
                    ).execute()
                )
            }
        ).block()
    }

    @Nested
    inner class SavePetWeightMeasurement {

        @Test
        fun `Should save and return the PetWeightMeasurement`() {
            val petId = UUID.randomUUID()
            insertPet(petId)

            val measurement = PetWeightMeasurement(
                id = PetWeightMeasurementId.create(),
                petId = PetId.of(petId),
                weightInKg = BigDecimal("5.20"),
                measuredOn = LocalDate.of(2026, 1, 15)
            )

            val saved = adapter.savePetWeightMeasurement(measurement).block()!!

            assertThat(saved)
                .isNotNull
                .extracting(
                    PetWeightMeasurement::id,
                    PetWeightMeasurement::petId,
                    PetWeightMeasurement::weightInKg,
                    PetWeightMeasurement::measuredOn
                )
                .containsExactly(
                    measurement.id,
                    measurement.petId,
                    BigDecimal("5.20"),
                    measurement.measuredOn
                )
        }

    }

    @Nested
    inner class FindPetWeightMeasurementsByPetId {

        @Test
        fun `Should return empty list when Pet has no weight measurements`() {
            val petId = UUID.randomUUID()
            insertPet(petId)

            val result = adapter.findPetWeightMeasurementsByPetId(PetId.of(petId)).blockList()

            assertThat(result).isEmpty()
        }

        @Test
        fun `Should return measurements ordered by measuredOn ascending`() {
            val petId = UUID.randomUUID()
            insertPet(petId)

            val newerMeasurement = PetWeightMeasurement(
                id = PetWeightMeasurementId.create(),
                petId = PetId.of(petId),
                weightInKg = BigDecimal("6.10"),
                measuredOn = LocalDate.of(2026, 3, 1)
            )
            val olderMeasurement = PetWeightMeasurement(
                id = PetWeightMeasurementId.create(),
                petId = PetId.of(petId),
                weightInKg = BigDecimal("5.50"),
                measuredOn = LocalDate.of(2026, 1, 1)
            )

            adapter.savePetWeightMeasurement(newerMeasurement).block()
            adapter.savePetWeightMeasurement(olderMeasurement).block()

            val result = adapter.findPetWeightMeasurementsByPetId(PetId.of(petId)).blockList()!!

            assertThat(result)
                .hasSize(2)
                .extracting(PetWeightMeasurement::measuredOn)
                .containsExactly(
                    LocalDate.of(2026, 1, 1),
                    LocalDate.of(2026, 3, 1)
                )
        }

    }

}
