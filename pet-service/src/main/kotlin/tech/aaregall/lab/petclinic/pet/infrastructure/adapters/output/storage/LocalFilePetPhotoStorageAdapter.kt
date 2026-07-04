package tech.aaregall.lab.petclinic.pet.infrastructure.adapters.output.storage

import io.micronaut.context.annotation.Value
import jakarta.inject.Singleton
import tech.aaregall.lab.petclinic.common.reactive.UnitReactive
import tech.aaregall.lab.petclinic.pet.application.ports.output.PetPhotoStorageOutputPort
import tech.aaregall.lab.petclinic.pet.domain.model.PetId
import java.io.File

// Local filesystem storage — not suitable for horizontally scaled deployments; swap adapter for S3/shared storage
@Singleton
class LocalFilePetPhotoStorageAdapter(
    @Value("\${petclinic.pets.photo.storage-dir}") private val storageDir: String
) : PetPhotoStorageOutputPort {

    override fun store(petId: PetId, photoBytes: ByteArray, contentType: String): UnitReactive<String> {
        val dir = File(storageDir)
        dir.mkdirs()
        val file = File(dir, petId.toString())
        file.writeBytes(photoBytes)
        return UnitReactive("/api/pets/$petId/photo")
    }

    override fun remove(petId: PetId): UnitReactive<Unit> {
        val file = File(storageDir, petId.toString())
        if (file.exists()) {
            file.delete()
        }
        return UnitReactive(Unit)
    }

}
