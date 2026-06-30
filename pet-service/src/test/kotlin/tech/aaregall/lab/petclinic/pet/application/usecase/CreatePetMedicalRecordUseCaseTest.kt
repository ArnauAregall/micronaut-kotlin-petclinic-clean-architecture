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
import tech.aaregall.lab.petclinic.pet.application.ports.input.CreatePetMedicalRecordCommand
import tech.aaregall.lab.petclinic.pet.application.ports.input.CreatePetMedicalRecordCommandException
import tech.aaregall.lab.petclinic.pet.application.ports.output.PetMedicalRecordOutputPort
import tech.aaregall.lab.petclinic.pet.application.ports.output.PetOutputPort
import tech.aaregall.lab.petclinic.pet.domain.model.Pet
import tech.aaregall.lab.petclinic.pet.domain.model.PetId
import tech.aaregall.lab.petclinic.pet.domain.model.PetMedicalRecord
import tech.aaregall.lab.petclinic.pet.domain.model.PetMedicalRecordType
import tech.aaregall.lab.petclinic.pet.domain.model.PetType
import java.time.LocalDate

@ExtendWith(MockKExtension::class)
internal class CreatePetMedicalRecordUseCaseTest {

    @MockK
    lateinit var petOutputPort: PetOutputPort

    @MockK
    lateinit var petMedicalRecordOutputPort: PetMedicalRecordOutputPort

    @InjectMockKs
    lateinit var useCase: CreatePetMedicalRecordUseCase

    private val petId = PetId.create()
    private val pet = Pet(id = petId, type = PetType.DOG, name = "Bimo", birthDate = LocalDate.now())

    @Nested
    inner class CreatePetMedicalRecord {

        @Test
        fun `Should create a medical record when pet exists`() {
            every { petOutputPort.loadPetById(petId) } returns UnitReactive(pet)
            every { petMedicalRecordOutputPort.savePetMedicalRecord(any()) } answers {
                UnitReactive(it.invocation.args.first() as PetMedicalRecord)
            }

            val command = CreatePetMedicalRecordCommand(
                petId = petId,
                date = LocalDate.of(2024, 6, 15),
                type = PetMedicalRecordType.VACCINATION,
                notes = "Annual rabies shot"
            )

            val result = useCase.createPetMedicalRecord(command).block()!!

            assertThat(result)
                .isNotNull
                .extracting(
                    PetMedicalRecord::petId,
                    PetMedicalRecord::date,
                    PetMedicalRecord::type,
                    PetMedicalRecord::notes
                )
                .containsExactly(
                    petId,
                    LocalDate.of(2024, 6, 15),
                    PetMedicalRecordType.VACCINATION,
                    "Annual rabies shot"
                )

            verify { petOutputPort.loadPetById(petId) }
            verify { petMedicalRecordOutputPort.savePetMedicalRecord(any()) }
        }

        @Test
        fun `Should throw CreatePetMedicalRecordCommandException when pet does not exist`() {
            every { petOutputPort.loadPetById(petId) } returns UnitReactive.empty()

            val command = CreatePetMedicalRecordCommand(
                petId = petId,
                date = LocalDate.now(),
                type = PetMedicalRecordType.DIAGNOSIS,
                notes = "Routine checkup"
            )

            assertThatCode { useCase.createPetMedicalRecord(command).block() }
                .isInstanceOf(CreatePetMedicalRecordCommandException::class.java)
                .hasMessageContaining("Failed to create PetMedicalRecord")
                .hasMessageContaining("Pet with ID $petId was not found")

            verify { petOutputPort.loadPetById(petId) }
            verify(exactly = 0) { petMedicalRecordOutputPort.savePetMedicalRecord(any()) }
        }

        @Test
        fun `Should propagate exception from output port`() {
            every { petOutputPort.loadPetById(petId) } returns UnitReactive(pet)
            every { petMedicalRecordOutputPort.savePetMedicalRecord(any()) } returns
                UnitReactive.error(RuntimeException("DB error"))

            val command = CreatePetMedicalRecordCommand(
                petId = petId,
                date = LocalDate.now(),
                type = PetMedicalRecordType.TREATMENT,
                notes = "Emergency treatment"
            )

            assertThatCode { useCase.createPetMedicalRecord(command).block() }
                .isInstanceOf(RuntimeException::class.java)
                .hasMessage("DB error")
        }

    }

}
