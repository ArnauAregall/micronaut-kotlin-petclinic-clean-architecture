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
import tech.aaregall.lab.petclinic.common.reactive.CollectionReactive
import tech.aaregall.lab.petclinic.pet.application.ports.input.SearchPetMedicalRecordsCommand
import tech.aaregall.lab.petclinic.pet.application.ports.output.PetMedicalRecordOutputPort
import tech.aaregall.lab.petclinic.pet.domain.model.PetId
import tech.aaregall.lab.petclinic.pet.domain.model.PetMedicalRecord
import tech.aaregall.lab.petclinic.pet.domain.model.PetMedicalRecordId
import tech.aaregall.lab.petclinic.pet.domain.model.PetMedicalRecordType
import java.time.LocalDate

@ExtendWith(MockKExtension::class)
internal class SearchPetMedicalRecordsUseCaseTest {

    @MockK
    lateinit var petMedicalRecordOutputPort: PetMedicalRecordOutputPort

    @InjectMockKs
    lateinit var useCase: SearchPetMedicalRecordsUseCase

    private val petId = PetId.create()

    @Nested
    inner class SearchPetMedicalRecords {

        @Test
        fun `Should return records when pet has medical history`() {
            val records = listOf(
                PetMedicalRecord(
                    id = PetMedicalRecordId.create(),
                    petId = petId,
                    date = LocalDate.of(2024, 6, 15),
                    type = PetMedicalRecordType.VACCINATION,
                    notes = "Annual rabies shot"
                ),
                PetMedicalRecord(
                    id = PetMedicalRecordId.create(),
                    petId = petId,
                    date = LocalDate.of(2024, 1, 10),
                    type = PetMedicalRecordType.DIAGNOSIS,
                    notes = "Minor infection"
                )
            )

            every { petMedicalRecordOutputPort.findPetMedicalRecords(petId, null, null) } returns
                CollectionReactive(records)

            val result = useCase.searchPetMedicalRecords(SearchPetMedicalRecordsCommand(petId)).blockList()!!

            assertThat(result)
                .hasSize(2)
                .extracting("type")
                .containsExactly(PetMedicalRecordType.VACCINATION, PetMedicalRecordType.DIAGNOSIS)

            verify { petMedicalRecordOutputPort.findPetMedicalRecords(petId, null, null) }
        }

        @Test
        fun `Should return empty list when pet has no medical records`() {
            every { petMedicalRecordOutputPort.findPetMedicalRecords(petId, null, null) } returns
                CollectionReactive(emptyList())

            val result = useCase.searchPetMedicalRecords(SearchPetMedicalRecordsCommand(petId)).blockList()!!

            assertThat(result).isEmpty()
        }

        @Test
        fun `Should throw IllegalArgumentException when from is after to`() {
            val from = LocalDate.of(2024, 6, 30)
            val to = LocalDate.of(2024, 1, 1)

            assertThatCode {
                useCase.searchPetMedicalRecords(SearchPetMedicalRecordsCommand(petId, from, to))
            }
                .isInstanceOf(IllegalArgumentException::class.java)
                .hasMessageContaining("'from' date")
                .hasMessageContaining("must not be after 'to' date")

            verify(exactly = 0) { petMedicalRecordOutputPort.findPetMedicalRecords(any(), any(), any()) }
        }

        @Test
        fun `Should pass through date range when from equals to`() {
            val date = LocalDate.of(2024, 6, 15)
            val record = PetMedicalRecord(
                id = PetMedicalRecordId.create(),
                petId = petId,
                date = date,
                type = PetMedicalRecordType.TREATMENT,
                notes = "Same day treatment"
            )

            every { petMedicalRecordOutputPort.findPetMedicalRecords(petId, date, date) } returns
                CollectionReactive(listOf(record))

            val result = useCase.searchPetMedicalRecords(
                SearchPetMedicalRecordsCommand(petId, date, date)
            ).blockList()!!

            assertThat(result).hasSize(1)
            verify { petMedicalRecordOutputPort.findPetMedicalRecords(petId, date, date) }
        }

    }

}
