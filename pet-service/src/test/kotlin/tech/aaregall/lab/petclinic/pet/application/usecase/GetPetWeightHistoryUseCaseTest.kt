package tech.aaregall.lab.petclinic.pet.application.usecase

import io.mockk.every
import io.mockk.impl.annotations.InjectMockKs
import io.mockk.impl.annotations.MockK
import io.mockk.junit5.MockKExtension
import io.mockk.verify
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import tech.aaregall.lab.petclinic.common.reactive.CollectionReactive
import tech.aaregall.lab.petclinic.common.reactive.UnitReactive
import tech.aaregall.lab.petclinic.pet.application.ports.input.GetPetWeightHistoryCommand
import tech.aaregall.lab.petclinic.pet.application.ports.output.PetOutputPort
import tech.aaregall.lab.petclinic.pet.application.ports.output.PetWeightMeasurementOutputPort
import tech.aaregall.lab.petclinic.pet.domain.model.Pet
import tech.aaregall.lab.petclinic.pet.domain.model.PetId
import tech.aaregall.lab.petclinic.pet.domain.model.PetType
import tech.aaregall.lab.petclinic.pet.domain.model.PetWeightMeasurement
import tech.aaregall.lab.petclinic.pet.domain.model.PetWeightMeasurementId
import java.math.BigDecimal
import java.time.LocalDate

@ExtendWith(MockKExtension::class)
internal class GetPetWeightHistoryUseCaseTest {

    @MockK
    lateinit var petOutputPort: PetOutputPort

    @MockK
    lateinit var petWeightMeasurementOutputPort: PetWeightMeasurementOutputPort

    @InjectMockKs
    lateinit var useCase: GetPetWeightHistoryUseCase

    @Nested
    inner class GetPetWeightHistory {

        private val pet = Pet(PetId.create(), PetType.CAT, "Garfield", LocalDate.now().minusYears(3))

        @Test
        fun `Should return empty CollectionReactive when Pet does not exist`() {
            every { petOutputPort.loadPetById(pet.id) } returns UnitReactive.empty()

            val command = GetPetWeightHistoryCommand(pet.id)
            val result = useCase.getPetWeightHistory(command)

            assertThat(result.blockList()).isEmpty()

            verify { petOutputPort.loadPetById(pet.id) }
            verify(exactly = 0) { petWeightMeasurementOutputPort.findPetWeightMeasurementsByPetId(any()) }
        }

        @Test
        fun `Should return empty CollectionReactive when Pet exists but has no weight measurements`() {
            every { petOutputPort.loadPetById(pet.id) } returns UnitReactive(pet)
            every { petWeightMeasurementOutputPort.findPetWeightMeasurementsByPetId(pet.id) } returns CollectionReactive(emptyList())

            val command = GetPetWeightHistoryCommand(pet.id)
            val result = useCase.getPetWeightHistory(command)

            assertThat(result.blockList()).isEmpty()

            verify { petOutputPort.loadPetById(pet.id) }
            verify { petWeightMeasurementOutputPort.findPetWeightMeasurementsByPetId(pet.id) }
        }

        @Test
        fun `Should return CollectionReactive with measurements ordered by measuredOn ascending when Pet exists and has measurements`() {
            val measurementOlder = PetWeightMeasurement(
                id = PetWeightMeasurementId.create(),
                petId = pet.id,
                weightInKg = BigDecimal("3.2"),
                measuredOn = LocalDate.now().minusMonths(6)
            )
            val measurementNewer = PetWeightMeasurement(
                id = PetWeightMeasurementId.create(),
                petId = pet.id,
                weightInKg = BigDecimal("3.8"),
                measuredOn = LocalDate.now().minusMonths(1)
            )

            every { petOutputPort.loadPetById(pet.id) } returns UnitReactive(pet)
            every { petWeightMeasurementOutputPort.findPetWeightMeasurementsByPetId(pet.id) } returns
                CollectionReactive(listOf(measurementOlder, measurementNewer))

            val command = GetPetWeightHistoryCommand(pet.id)
            val result = useCase.getPetWeightHistory(command)

            assertThat(result.blockList())
                .hasSize(2)
                .containsExactly(measurementOlder, measurementNewer)

            verify { petOutputPort.loadPetById(pet.id) }
            verify { petWeightMeasurementOutputPort.findPetWeightMeasurementsByPetId(pet.id) }
        }

    }

}
