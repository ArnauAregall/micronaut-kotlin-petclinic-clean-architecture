package tech.aaregall.lab.petclinic.pet.infrastructure.adapters.output.persistence

import io.micronaut.data.model.query.builder.sql.Dialect
import io.micronaut.data.r2dbc.annotation.R2dbcRepository
import io.micronaut.data.repository.reactive.ReactorCrudRepository
import reactor.core.publisher.Flux
import java.util.UUID

@R2dbcRepository(dialect = Dialect.POSTGRES)
internal interface PetWeightMeasurementR2dbcRepository : ReactorCrudRepository<PetWeightMeasurementPersistenceEntity, UUID> {

    fun findByPetIdOrderByMeasuredOnAsc(petId: UUID): Flux<PetWeightMeasurementPersistenceEntity>

}
