package tech.aaregall.lab.petclinic.pet.infrastructure.adapters.input.http.mapper

import jakarta.inject.Singleton
import tech.aaregall.lab.petclinic.pet.application.ports.input.CreatePetMedicalRecordCommand
import tech.aaregall.lab.petclinic.pet.domain.model.PetId
import tech.aaregall.lab.petclinic.pet.domain.model.PetMedicalRecord
import tech.aaregall.lab.petclinic.pet.domain.model.PetMedicalRecordType
import tech.aaregall.lab.petclinic.pet.infrastructure.adapters.input.http.dto.request.CreatePetMedicalRecordRequest
import tech.aaregall.lab.petclinic.pet.infrastructure.adapters.input.http.dto.response.PetMedicalRecordResponse

@Singleton
class PetMedicalRecordHttpMapper {

    fun mapCreateRequestToCommand(petId: PetId, request: CreatePetMedicalRecordRequest): CreatePetMedicalRecordCommand =
        CreatePetMedicalRecordCommand(
            petId = petId,
            date = request.date!!,
            type = PetMedicalRecordType.valueOf(request.type!!),
            notes = request.notes!!
        )

    fun mapToResponse(record: PetMedicalRecord): PetMedicalRecordResponse =
        PetMedicalRecordResponse(
            id = record.id.toString(),
            date = record.date,
            type = record.type.toString(),
            notes = record.notes
        )

}
