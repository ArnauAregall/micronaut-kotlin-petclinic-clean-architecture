package tech.aaregall.lab.petclinic.pet.infrastructure.adapters.input.http

import io.micronaut.http.HttpResponse
import io.micronaut.http.MutableHttpResponse
import io.micronaut.http.annotation.Body
import io.micronaut.http.annotation.Controller
import io.micronaut.http.annotation.Get
import io.micronaut.http.annotation.PathVariable
import io.micronaut.http.annotation.Post
import jakarta.validation.Valid
import reactor.core.publisher.Mono
import tech.aaregall.lab.petclinic.pet.application.ports.input.GetPetWeightHistoryCommand
import tech.aaregall.lab.petclinic.pet.application.ports.input.GetPetWeightHistoryInputPort
import tech.aaregall.lab.petclinic.pet.application.ports.input.LoadPetCommand
import tech.aaregall.lab.petclinic.pet.application.ports.input.LoadPetInputPort
import tech.aaregall.lab.petclinic.pet.application.ports.input.LogPetWeightCommand
import tech.aaregall.lab.petclinic.pet.application.ports.input.LogPetWeightInputPort
import tech.aaregall.lab.petclinic.pet.domain.model.PetId
import tech.aaregall.lab.petclinic.pet.infrastructure.adapters.input.http.dto.request.LogPetWeightRequest
import tech.aaregall.lab.petclinic.pet.infrastructure.adapters.input.http.dto.response.PetWeightMeasurementResponse
import tech.aaregall.lab.petclinic.pet.infrastructure.adapters.input.http.mapper.PetWeightHttpMapper
import java.util.UUID

@Controller("/api/pets/{id}/weights")
private open class PetWeightController(
    private val logPetWeightInputPort: LogPetWeightInputPort,
    private val loadPetInputPort: LoadPetInputPort,
    private val getPetWeightHistoryInputPort: GetPetWeightHistoryInputPort,
    private val petWeightHttpMapper: PetWeightHttpMapper
) {

    @Post
    open fun logWeight(
        @PathVariable id: UUID,
        @Body @Valid request: LogPetWeightRequest
    ): Mono<MutableHttpResponse<PetWeightMeasurementResponse>> =
        logPetWeightInputPort.logPetWeight(
            LogPetWeightCommand(
                petId = PetId.of(id),
                weightInKg = request.weightInKg!!,
                measuredOn = request.measuredOn!!
            )
        )
            .map { petWeightHttpMapper.mapToResponse(it) }
            .map { HttpResponse.created(it) }
            .toMono()

    @Get
    open fun getWeightHistory(
        @PathVariable id: UUID
    ): Mono<MutableHttpResponse<List<PetWeightMeasurementResponse>>> {
        val petId = PetId.of(id)
        return loadPetInputPort.loadPet(LoadPetCommand(petId))
            .toMono()
            .flatMap {
                getPetWeightHistoryInputPort.getPetWeightHistory(GetPetWeightHistoryCommand(petId))
                    .toFlux()
                    .map { petWeightHttpMapper.mapToResponse(it) }
                    .collectList()
            }
            .map { HttpResponse.ok(it) }
    }

}
