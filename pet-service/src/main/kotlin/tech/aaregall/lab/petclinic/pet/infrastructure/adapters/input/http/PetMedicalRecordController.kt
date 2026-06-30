package tech.aaregall.lab.petclinic.pet.infrastructure.adapters.input.http

import io.micronaut.http.HttpResponse
import io.micronaut.http.MutableHttpResponse
import io.micronaut.http.annotation.Body
import io.micronaut.http.annotation.Controller
import io.micronaut.http.annotation.Get
import io.micronaut.http.annotation.PathVariable
import io.micronaut.http.annotation.Post
import io.micronaut.http.annotation.QueryValue
import io.micronaut.security.annotation.Secured
import jakarta.validation.Valid
import reactor.core.publisher.Mono
import tech.aaregall.lab.petclinic.pet.application.ports.input.CreatePetMedicalRecordInputPort
import tech.aaregall.lab.petclinic.pet.application.ports.input.SearchPetMedicalRecordsCommand
import tech.aaregall.lab.petclinic.pet.application.ports.input.SearchPetMedicalRecordsInputPort
import tech.aaregall.lab.petclinic.pet.domain.model.PetId
import tech.aaregall.lab.petclinic.pet.infrastructure.adapters.input.http.dto.request.CreatePetMedicalRecordRequest
import tech.aaregall.lab.petclinic.pet.infrastructure.adapters.input.http.dto.response.PetMedicalRecordResponse
import tech.aaregall.lab.petclinic.pet.infrastructure.adapters.input.http.mapper.PetMedicalRecordHttpMapper
import java.time.LocalDate
import java.util.UUID

@Controller("/api/pets/{petId}/medical-records")
@Secured("VET", "ADMIN")
private open class PetMedicalRecordController(
    private val createPetMedicalRecordInputPort: CreatePetMedicalRecordInputPort,
    private val searchPetMedicalRecordsInputPort: SearchPetMedicalRecordsInputPort,
    private val petMedicalRecordHttpMapper: PetMedicalRecordHttpMapper
) {

    @Post
    open fun createMedicalRecord(
        @PathVariable petId: UUID,
        @Body @Valid request: CreatePetMedicalRecordRequest
    ): Mono<MutableHttpResponse<PetMedicalRecordResponse>> =
        createPetMedicalRecordInputPort.createPetMedicalRecord(
            petMedicalRecordHttpMapper.mapCreateRequestToCommand(PetId.of(petId), request)
        )
            .map { petMedicalRecordHttpMapper.mapToResponse(it) }
            .map { HttpResponse.created(it) }
            .toMono()

    @Get
    open fun searchMedicalRecords(
        @PathVariable petId: UUID,
        @QueryValue(defaultValue = "") from: String?,
        @QueryValue(defaultValue = "") to: String?
    ): Mono<MutableHttpResponse<List<PetMedicalRecordResponse>>> {
        val fromDate = from?.takeIf { it.isNotBlank() }?.let { LocalDate.parse(it) }
        val toDate = to?.takeIf { it.isNotBlank() }?.let { LocalDate.parse(it) }
        return searchPetMedicalRecordsInputPort.searchPetMedicalRecords(
            SearchPetMedicalRecordsCommand(PetId.of(petId), fromDate, toDate)
        )
            .map { petMedicalRecordHttpMapper.mapToResponse(it) }
            .toFlux()
            .collectList()
            .map { HttpResponse.ok(it) }
    }

}
