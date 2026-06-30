package tech.aaregall.lab.petclinic.pet.infrastructure.adapters.output.persistence

import jakarta.inject.Singleton
import tech.aaregall.lab.petclinic.common.reactive.CollectionReactive
import tech.aaregall.lab.petclinic.common.reactive.UnitReactive
import tech.aaregall.lab.petclinic.pet.application.ports.output.PetMedicalRecordOutputPort
import tech.aaregall.lab.petclinic.pet.domain.model.PetId
import tech.aaregall.lab.petclinic.pet.domain.model.PetMedicalRecord
import java.time.LocalDate
import java.util.UUID

@Singleton
internal class PetMedicalRecordPersistenceAdapter(
    private val petMedicalRecordR2dbcRepository: PetMedicalRecordR2dbcRepository,
    private val petMedicalRecordPersistenceMapper: PetMedicalRecordPersistenceMapper
) : PetMedicalRecordOutputPort {

    override fun savePetMedicalRecord(record: PetMedicalRecord): UnitReactive<PetMedicalRecord> =
        UnitReactive(
            petMedicalRecordR2dbcRepository.save(petMedicalRecordPersistenceMapper.mapToEntity(record))
                .map(petMedicalRecordPersistenceMapper::mapToDomain)
        )

    override fun findPetMedicalRecords(petId: PetId, from: LocalDate?, to: LocalDate?): CollectionReactive<PetMedicalRecord> =
        CollectionReactive(
            petMedicalRecordR2dbcRepository.findByPetIdAndOptionalDateRange(
                UUID.fromString(petId.toString()), from, to
            ).map(petMedicalRecordPersistenceMapper::mapToDomain)
        )

}
