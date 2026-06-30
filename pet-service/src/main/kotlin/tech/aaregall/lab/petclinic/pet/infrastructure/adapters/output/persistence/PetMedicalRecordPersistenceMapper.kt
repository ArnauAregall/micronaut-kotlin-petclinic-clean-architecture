package tech.aaregall.lab.petclinic.pet.infrastructure.adapters.output.persistence

import jakarta.inject.Singleton
import tech.aaregall.lab.petclinic.pet.domain.model.PetId
import tech.aaregall.lab.petclinic.pet.domain.model.PetMedicalRecord
import tech.aaregall.lab.petclinic.pet.domain.model.PetMedicalRecordId
import tech.aaregall.lab.petclinic.pet.domain.model.PetMedicalRecordType
import java.util.UUID

@Singleton
internal class PetMedicalRecordPersistenceMapper {

    fun mapToDomain(entity: PetMedicalRecordPersistenceEntity): PetMedicalRecord =
        PetMedicalRecord(
            id = PetMedicalRecordId.of(entity.id),
            petId = PetId.of(entity.petId),
            date = entity.recordDate,
            type = PetMedicalRecordType.valueOf(entity.type),
            notes = entity.notes
        )

    fun mapToEntity(record: PetMedicalRecord): PetMedicalRecordPersistenceEntity =
        PetMedicalRecordPersistenceEntity(
            id = UUID.fromString(record.id.toString()),
            petId = UUID.fromString(record.petId.toString()),
            recordDate = record.date,
            type = record.type.toString(),
            notes = record.notes
        )

}
