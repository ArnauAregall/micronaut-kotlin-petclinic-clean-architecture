package tech.aaregall.lab.petclinic.pet.application.usecase

import io.mockk.every
import io.mockk.impl.annotations.InjectMockKs
import io.mockk.impl.annotations.MockK
import io.mockk.junit5.MockKExtension
import io.mockk.verify
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatCode
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import tech.aaregall.lab.petclinic.common.reactive.UnitReactive
import tech.aaregall.lab.petclinic.pet.application.ports.input.LogPetWeightCommand
import tech.aaregall.lab.petclinic.pet.application.ports.output.PetOutputPort
import tech.aaregall.lab.petclinic.pet.application.ports.output.PetWeightMeasurementOutputPort
import tech.aaregall.lab.petclinic.pet.domain.model.Pet
import tech.aaregall.lab.petclinic.pet.domain.model.PetId
import tech.aaregall.lab.petclinic.pet.domain.model.PetType
import tech.aaregall.lab.petclinic.pet.domain.model.PetWeightMeasurement
import java.math.BigDecimal
import java.time.LocalDate

@ExtendWith(MockKExtension::class)
internal class LogPetWeightUseCaseTest {

    @MockK
    lateinit var petOutputPort: PetOutputPort

    @MockK
    lateinit var petWeightMeasurementOutputPort: PetWeightMeasurementOutputPort

    @InjectMockKs
    lateinit var useCase: LogPetWeightUseCase

    @Nested
    inner class LogPetWeight {

        private val pet = Pet(PetId.create(), PetType.DOG, "Snoopy", LocalDate.now())

        @Test
        fun `Should return empty UnitReactive when Pet does not exist`() {
            every { petOutputPort.loadPetById(pet.id) } returns UnitReactive.empty()

            val command = LogPetWeightCommand(pet.id, BigDecimal("4.5"), LocalDate.now())
            val result = useCase.logPetWeight(command)

            assertThat(result.block()).isNull()

            verify { petOutputPort.loadPetById(pet.id) }
            verify(exactly = 0) { petWeightMeasurementOutputPort.savePetWeightMeasurement(any()) }
        }

        @Test
        fun `Should return errored UnitReactive when weight is zero or negative`() {
            every { petOutputPort.loadPetById(pet.id) } returns UnitReactive(pet)
            every { petWeightMeasurementOutputPort.savePetWeightMeasurement(any()) } answers {
                val measurement = it.invocation.args.first() as PetWeightMeasurement
                UnitReactive(measurement)
            }

            val command = LogPetWeightCommand(pet.id, BigDecimal("0"), LocalDate.now())
            val result = useCase.logPetWeight(command)

            assertThatCode { result.block() }
                .isInstanceOf(IllegalArgumentException::class.java)
                .hasMessageContaining("weightInKg must be greater than zero")
        }

        @Test
        fun `Should return errored UnitReactive when measuredOn is a future date`() {
            every { petOutputPort.loadPetById(pet.id) } returns UnitReactive(pet)
            every { petWeightMeasurementOutputPort.savePetWeightMeasurement(any()) } answers {
                val measurement = it.invocation.args.first() as PetWeightMeasurement
                UnitReactive(measurement)
            }

            val command = LogPetWeightCommand(pet.id, BigDecimal("4.5"), LocalDate.now().plusDays(1))
            val result = useCase.logPetWeight(command)

            assertThatCode { result.block() }
                .isInstanceOf(IllegalArgumentException::class.java)
                .hasMessageContaining("measuredOn cannot be a future date")
        }

        @Test
        fun `Should return saved PetWeightMeasurement when Pet exists and measurement is valid`() {
            every { petOutputPort.loadPetById(pet.id) } returns UnitReactive(pet)
            every { petWeightMeasurementOutputPort.savePetWeightMeasurement(any()) } answers {
                val measurement = it.invocation.args.first() as PetWeightMeasurement
                UnitReactive(measurement)
            }

            val command = LogPetWeightCommand(pet.id, BigDecimal("4.5"), LocalDate.now())
            val result = useCase.logPetWeight(command)

            val measurement = result.block()!!

            assertThat(measurement)
                .isNotNull
                .extracting(PetWeightMeasurement::petId, PetWeightMeasurement::weightInKg, PetWeightMeasurement::measuredOn)
                .containsExactly(pet.id, BigDecimal("4.5"), LocalDate.now())

            verify { petOutputPort.loadPetById(pet.id) }
            verify { petWeightMeasurementOutputPort.savePetWeightMeasurement(any()) }
        }

    }

}
