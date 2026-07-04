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
import tech.aaregall.lab.petclinic.pet.application.ports.input.RemovePetProfilePhotoCommand
import tech.aaregall.lab.petclinic.pet.application.ports.output.PetOutputPort
import tech.aaregall.lab.petclinic.pet.application.ports.output.PetPhotoStorageOutputPort
import tech.aaregall.lab.petclinic.pet.domain.model.Pet
import tech.aaregall.lab.petclinic.pet.domain.model.PetId
import tech.aaregall.lab.petclinic.pet.domain.model.PetType
import java.time.LocalDate

@ExtendWith(MockKExtension::class)
internal class RemovePetProfilePhotoUseCaseTest {

    @MockK
    lateinit var petOutputPort: PetOutputPort

    @MockK
    lateinit var petPhotoStorageOutputPort: PetPhotoStorageOutputPort

    @InjectMockKs
    lateinit var useCase: RemovePetProfilePhotoUseCase

    @Nested
    inner class RemovePetProfilePhoto {

        @Test
        fun `It should return an empty UnitReactive when the Pet does not exist`() {
            val petId = PetId.create()

            every { petOutputPort.loadPetById(petId) } answers { UnitReactive.empty() }

            val result = useCase.removePetProfilePhoto(RemovePetProfilePhotoCommand(petId))

            assertThat(result.block()).isNull()

            verify { petOutputPort.loadPetById(petId) }
            verify(exactly = 0) { petPhotoStorageOutputPort.remove(any()) }
            verify(exactly = 0) { petOutputPort.updatePet(any()) }
        }

        @Test
        fun `It should remove photo and update pet when pet has a photo set`() {
            val petId = PetId.create()
            val pet = Pet(petId, PetType.DOG, "Snoopy", LocalDate.now(), profilePhotoUrl = "/api/pets/$petId/photo")

            every { petOutputPort.loadPetById(petId) } answers { UnitReactive(pet) }
            every { petPhotoStorageOutputPort.remove(petId) } answers { UnitReactive(Unit) }
            every { petOutputPort.updatePet(any(Pet::class)) } answers { UnitReactive(args.first() as Pet) }

            val result = useCase.removePetProfilePhoto(RemovePetProfilePhotoCommand(petId))

            assertThatCode { result.block() }
                .doesNotThrowAnyException()

            verify { petOutputPort.loadPetById(petId) }
            verify { petPhotoStorageOutputPort.remove(petId) }
            verify { petOutputPort.updatePet(match { it.profilePhotoUrl == null }) }
        }

        @Test
        fun `It should remove photo and update pet when pet has no photo set (idempotent)`() {
            val petId = PetId.create()
            val pet = Pet(petId, PetType.CAT, "Garfield", LocalDate.now(), profilePhotoUrl = null)

            every { petOutputPort.loadPetById(petId) } answers { UnitReactive(pet) }
            every { petPhotoStorageOutputPort.remove(petId) } answers { UnitReactive(Unit) }
            every { petOutputPort.updatePet(any(Pet::class)) } answers { UnitReactive(args.first() as Pet) }

            val result = useCase.removePetProfilePhoto(RemovePetProfilePhotoCommand(petId))

            assertThatCode { result.block() }
                .doesNotThrowAnyException()

            verify { petOutputPort.loadPetById(petId) }
            verify { petPhotoStorageOutputPort.remove(petId) }
            verify { petOutputPort.updatePet(match { it.profilePhotoUrl == null }) }
        }

    }

}
