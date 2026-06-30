package tech.aaregall.lab.petclinic.pet.infrastructure.adapters.output.persistence

import io.micronaut.data.annotation.Query
import io.micronaut.data.model.query.builder.sql.Dialect
import io.micronaut.data.r2dbc.annotation.R2dbcRepository
import io.micronaut.data.repository.reactive.ReactorCrudRepository
import reactor.core.publisher.Flux
import java.time.LocalDate
import java.util.UUID

@R2dbcRepository(dialect = Dialect.POSTGRES)
internal interface PetMedicalRecordR2dbcRepository : ReactorCrudRepository<PetMedicalRecordPersistenceEntity, UUID> {

    @Query("""
        SELECT * FROM pet_medical_records
        WHERE pet_id = :petId
          AND (:from IS NULL OR record_date >= :from)
          AND (:to IS NULL OR record_date <= :to)
        ORDER BY record_date DESC
    """)
    fun findByPetIdAndOptionalDateRange(petId: UUID, from: LocalDate?, to: LocalDate?): Flux<PetMedicalRecordPersistenceEntity>

}
