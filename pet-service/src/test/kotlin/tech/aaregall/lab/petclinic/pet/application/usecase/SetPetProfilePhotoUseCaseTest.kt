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
import tech.aaregall.lab.petclinic.pet.application.ports.input.SetPetProfilePhotoCommand
import tech.aaregall.lab.petclinic.pet.application.ports.output.PetOutputPort
import tech.aaregall.lab.petclinic.pet.application.ports.output.PetPhotoStorageOutputPort
import tech.aaregall.lab.petclinic.pet.domain.model.Pet
import tech.aaregall.lab.petclinic.pet.domain.model.PetId
import tech.aaregall.lab.petclinic.pet.domain.model.PetType
import java.time.LocalDate

@ExtendWith(MockKExtension::class)
internal class SetPetProfilePhotoUseCaseTest {

    @MockK
    lateinit var petOutputPort: PetOutputPort

    @MockK
    lateinit var petPhotoStorageOutputPort: PetPhotoStorageOutputPort

    @InjectMockKs
    lateinit var useCase: SetPetProfilePhotoUseCase

    @Nested
    inner class SetPetProfilePhoto {

        @Test
        fun `It should return an empty UnitReactive when the Pet does not exist`() {
            val petId = PetId.create()

            every { petOutputPort.loadPetById(petId) } answers { UnitReactive.empty() }

            val result = useCase.setPetProfilePhoto(SetPetProfilePhotoCommand(petId, ByteArray(0), "image/jpeg"))

            assertThat(result.block()).isNull()

            verify { petOutputPort.loadPetById(petId) }
            verify(exactly = 0) { petPhotoStorageOutputPort.store(any(), any(), any()) }
            verify(exactly = 0) { petOutputPort.updatePet(any()) }
        }

        @Test
        fun `It should return an errored UnitReactive when the storage fails`() {
            val petId = PetId.create()
            val pet = Pet(petId, PetType.DOG, "Snoopy", LocalDate.now())

            every { petOutputPort.loadPetById(petId) } answers { UnitReactive(pet) }
            every { petPhotoStorageOutputPort.store(petId, any(), "image/jpeg") } answers {
                UnitReactive.error(RuntimeException("Storage unavailable"))
            }

            val result = useCase.setPetProfilePhoto(SetPetProfilePhotoCommand(petId, ByteArray(10), "image/jpeg"))

            assertThatCode { result.block() }
                .isInstanceOf(RuntimeException::class.java)
                .hasMessage("Storage unavailable")

            verify { petOutputPort.loadPetById(petId) }
            verify { petPhotoStorageOutputPort.store(petId, any(), "image/jpeg") }
            verify(exactly = 0) { petOutputPort.updatePet(any()) }
        }

        @Test
        fun `It should store the photo and update the pet with the returned URL`() {
            val petId = PetId.create()
            val pet = Pet(petId, PetType.CAT, "Garfield", LocalDate.now())
            val expectedUrl = "/api/pets/$petId/photo"

            every { petOutputPort.loadPetById(petId) } answers { UnitReactive(pet) }
            every { petPhotoStorageOutputPort.store(petId, any(), "image/jpeg") } answers { UnitReactive(expectedUrl) }
            every { petOutputPort.updatePet(any(Pet::class)) } answers { UnitReactive(args.first() as Pet) }

            val result = useCase.setPetProfilePhoto(SetPetProfilePhotoCommand(petId, ByteArray(10), "image/jpeg"))

            assertThat(result.block()!!)
                .isNotNull
                .isInstanceOf(Pet::class.java)
                .satisfies { assertThat(it.profilePhotoUrl).isEqualTo(expectedUrl) }

            verify { petOutputPort.loadPetById(petId) }
            verify { petPhotoStorageOutputPort.store(petId, any(), "image/jpeg") }
            verify { petOutputPort.updatePet(any(Pet::class)) }
        }

    }

}
