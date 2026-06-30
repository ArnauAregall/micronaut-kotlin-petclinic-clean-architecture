package tech.aaregall.lab.petclinic.pet.infrastructure.adapters.input.http

import io.micronaut.data.r2dbc.operations.R2dbcOperations
import io.micronaut.http.HttpStatus
import io.micronaut.runtime.server.EmbeddedServer
import io.micronaut.test.extensions.junit5.annotation.MicronautTest
import io.micronaut.test.extensions.testresources.annotation.TestResourcesProperties
import io.restassured.http.ContentType.JSON
import io.restassured.module.kotlin.extensions.Given
import io.restassured.module.kotlin.extensions.Then
import io.restassured.module.kotlin.extensions.When
import org.assertj.core.api.Assertions.assertThatCode
import org.hamcrest.CoreMatchers.allOf
import org.hamcrest.CoreMatchers.containsString
import org.hamcrest.CoreMatchers.notNullValue
import org.hamcrest.Matchers.equalTo
import org.hamcrest.Matchers.hasSize
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.reactivestreams.Publisher
import reactor.core.publisher.Mono
import tech.aaregall.lab.petclinic.pet.application.ports.input.CreatePetCommand
import tech.aaregall.lab.petclinic.pet.application.ports.input.CreatePetInputPort
import tech.aaregall.lab.petclinic.pet.application.ports.input.CreatePetMedicalRecordCommand
import tech.aaregall.lab.petclinic.pet.application.ports.input.CreatePetMedicalRecordInputPort
import tech.aaregall.lab.petclinic.pet.domain.model.PetId
import tech.aaregall.lab.petclinic.pet.domain.model.PetMedicalRecordType
import tech.aaregall.lab.petclinic.pet.domain.model.PetType
import tech.aaregall.lab.petclinic.testresources.flyway.CleanDatabase
import tech.aaregall.lab.petclinic.testresources.keycloak.KeycloakFixture.Companion.getAuthorizationBearer
import tech.aaregall.lab.petclinic.testresources.keycloak.KeycloakPropsProvider
import tech.aaregall.lab.petclinic.testresources.keycloak.KeycloakUser.ADMIN_TEST_USER
import tech.aaregall.lab.petclinic.testresources.keycloak.KeycloakUser.SYSTEM_TEST_USER
import tech.aaregall.lab.petclinic.testresources.keycloak.KeycloakUser.VET_TEST_USER
import java.time.LocalDate
import java.util.UUID.randomUUID

@MicronautTest(transactional = false)
@CleanDatabase
@TestResourcesProperties(providers = [KeycloakPropsProvider::class])
internal class PetMedicalRecordControllerIT(
    private val embeddedServer: EmbeddedServer,
    private val createPetInputPort: CreatePetInputPort,
    private val createPetMedicalRecordInputPort: CreatePetMedicalRecordInputPort,
    private val r2dbc: R2dbcOperations
) {

    private fun createPet(): PetId =
        createPetInputPort.createPet(
            CreatePetCommand(type = PetType.DOG, name = "Bimo", birthDate = LocalDate.of(2020, 1, 1), ownerIdentityId = null)
        ).block()!!.id

    private fun createMedicalRecord(petId: PetId, date: LocalDate, type: PetMedicalRecordType, notes: String) =
        createPetMedicalRecordInputPort.createPetMedicalRecord(
            CreatePetMedicalRecordCommand(petId = petId, date = date, type = type, notes = notes)
        ).block()!!

    @Nested
    inner class CreateMedicalRecord {

        @Test
        fun `Should return 401 when no Authorization header`() {
            val petId = createPet()

            Given {
                contentType(JSON)
                body("""{"date": "2024-06-15", "type": "VACCINATION", "notes": "Annual shot"}""")
            } When {
                port(embeddedServer.port)
                post("/api/pets/$petId/medical-records")
            } Then {
                statusCode(HttpStatus.UNAUTHORIZED.code)
            }
        }

        @Test
        fun `Should return 403 when user has wrong role`() {
            val petId = createPet()

            Given {
                contentType(JSON)
                header(getAuthorizationBearer(SYSTEM_TEST_USER))
                body("""{"date": "2024-06-15", "type": "VACCINATION", "notes": "Annual shot"}""")
            } When {
                port(embeddedServer.port)
                post("/api/pets/$petId/medical-records")
            } Then {
                statusCode(HttpStatus.FORBIDDEN.code)
            }
        }

        @Test
        fun `Should create record as VET and return 201`() {
            val petId = createPet()

            Given {
                contentType(JSON)
                header(getAuthorizationBearer(VET_TEST_USER))
                body("""{"date": "2024-06-15", "type": "VACCINATION", "notes": "Annual rabies shot"}""")
            } When {
                port(embeddedServer.port)
                post("/api/pets/$petId/medical-records")
            } Then {
                statusCode(HttpStatus.CREATED.code)
                body(
                    "id", notNullValue(),
                    "date", equalTo("2024-06-15"),
                    "type", equalTo("VACCINATION"),
                    "notes", equalTo("Annual rabies shot")
                )
            }
        }

        @Test
        fun `Should create record as ADMIN and return 201`() {
            val petId = createPet()

            Given {
                contentType(JSON)
                header(getAuthorizationBearer(ADMIN_TEST_USER))
                body("""{"date": "2024-03-10", "type": "DIAGNOSIS", "notes": "Seasonal allergies"}""")
            } When {
                port(embeddedServer.port)
                post("/api/pets/$petId/medical-records")
            } Then {
                statusCode(HttpStatus.CREATED.code)
                body(
                    "id", notNullValue(),
                    "date", equalTo("2024-03-10"),
                    "type", equalTo("DIAGNOSIS"),
                    "notes", equalTo("Seasonal allergies")
                )
            }
        }

        @Test
        fun `Should return 400 when required fields are missing`() {
            val petId = createPet()

            Given {
                contentType(JSON)
                header(getAuthorizationBearer(VET_TEST_USER))
                body("""{"date": null, "type": "", "notes": ""}""")
            } When {
                port(embeddedServer.port)
                post("/api/pets/$petId/medical-records")
            } Then {
                statusCode(HttpStatus.BAD_REQUEST.code)
                body(
                    "message", equalTo("Bad Request"),
                    "_embedded.errors.size()", equalTo(3)
                )
            }
        }

        @Test
        fun `Should return 400 when pet does not exist`() {
            val unknownPetId = randomUUID()

            Given {
                contentType(JSON)
                header(getAuthorizationBearer(VET_TEST_USER))
                body("""{"date": "2024-06-15", "type": "VACCINATION", "notes": "Shot"}""")
            } When {
                port(embeddedServer.port)
                post("/api/pets/$unknownPetId/medical-records")
            } Then {
                statusCode(HttpStatus.BAD_REQUEST.code)
                body(
                    "_embedded.errors[0].message", allOf(
                        containsString("Failed to create PetMedicalRecord"),
                        containsString("Pet with ID $unknownPetId was not found")
                    )
                )
            }
        }

    }

    @Nested
    inner class SearchMedicalRecords {

        @Test
        fun `Should return 401 when no Authorization header`() {
            val petId = createPet()

            Given {
                contentType(JSON)
            } When {
                port(embeddedServer.port)
                get("/api/pets/$petId/medical-records")
            } Then {
                statusCode(HttpStatus.UNAUTHORIZED.code)
            }
        }

        @Test
        fun `Should return 403 when user has wrong role`() {
            val petId = createPet()

            Given {
                header(getAuthorizationBearer(SYSTEM_TEST_USER))
            } When {
                port(embeddedServer.port)
                get("/api/pets/$petId/medical-records")
            } Then {
                statusCode(HttpStatus.FORBIDDEN.code)
            }
        }

        @Test
        fun `Should return 200 with empty list when no medical records exist`() {
            val petId = createPet()

            Given {
                header(getAuthorizationBearer(VET_TEST_USER))
            } When {
                port(embeddedServer.port)
                get("/api/pets/$petId/medical-records")
            } Then {
                statusCode(HttpStatus.OK.code)
                body("$", hasSize<Any>(0))
            }
        }

        @Test
        fun `Should return 200 with records in reverse chronological order`() {
            val petId = createPet()
            createMedicalRecord(petId, LocalDate.of(2024, 1, 10), PetMedicalRecordType.DIAGNOSIS, "Early diagnosis")
            createMedicalRecord(petId, LocalDate.of(2024, 6, 15), PetMedicalRecordType.VACCINATION, "Summer vaccine")
            createMedicalRecord(petId, LocalDate.of(2024, 3, 20), PetMedicalRecordType.TREATMENT, "Spring treatment")

            Given {
                header(getAuthorizationBearer(VET_TEST_USER))
            } When {
                port(embeddedServer.port)
                get("/api/pets/$petId/medical-records")
            } Then {
                statusCode(HttpStatus.OK.code)
                body(
                    "$.size()", equalTo(3),
                    "[0].date", equalTo("2024-06-15"),
                    "[1].date", equalTo("2024-03-20"),
                    "[2].date", equalTo("2024-01-10")
                )
            }
        }

        @Test
        fun `Should return 200 with filtered records when from and to are supplied`() {
            val petId = createPet()
            createMedicalRecord(petId, LocalDate.of(2024, 1, 10), PetMedicalRecordType.DIAGNOSIS, "January")
            createMedicalRecord(petId, LocalDate.of(2024, 3, 20), PetMedicalRecordType.TREATMENT, "March")
            createMedicalRecord(petId, LocalDate.of(2024, 6, 15), PetMedicalRecordType.VACCINATION, "June")

            Given {
                header(getAuthorizationBearer(ADMIN_TEST_USER))
                queryParam("from", "2024-02-01")
                queryParam("to", "2024-05-31")
            } When {
                port(embeddedServer.port)
                get("/api/pets/$petId/medical-records")
            } Then {
                statusCode(HttpStatus.OK.code)
                body(
                    "$.size()", equalTo(1),
                    "[0].notes", equalTo("March")
                )
            }
        }

        @Test
        fun `Should return 400 when from is after to`() {
            val petId = createPet()

            Given {
                header(getAuthorizationBearer(VET_TEST_USER))
                queryParam("from", "2024-06-30")
                queryParam("to", "2024-01-01")
            } When {
                port(embeddedServer.port)
                get("/api/pets/$petId/medical-records")
            } Then {
                statusCode(HttpStatus.BAD_REQUEST.code)
                body(
                    "_embedded.errors[0].message", allOf(
                        containsString("'from' date"),
                        containsString("must not be after 'to' date")
                    )
                )
            }
        }

    }

    @Nested
    inner class ImmutabilityAtHttpLayer {

        @Test
        fun `Should return 405 for PUT`() {
            val petId = createPet()

            Given {
                contentType(JSON)
                header(getAuthorizationBearer(VET_TEST_USER))
                body("""{}""")
            } When {
                port(embeddedServer.port)
                put("/api/pets/$petId/medical-records/${randomUUID()}")
            } Then {
                statusCode(HttpStatus.METHOD_NOT_ALLOWED.code)
            }
        }

        @Test
        fun `Should return 405 for PATCH`() {
            val petId = createPet()

            Given {
                contentType(JSON)
                header(getAuthorizationBearer(VET_TEST_USER))
                body("""{}""")
            } When {
                port(embeddedServer.port)
                patch("/api/pets/$petId/medical-records/${randomUUID()}")
            } Then {
                statusCode(HttpStatus.METHOD_NOT_ALLOWED.code)
            }
        }

        @Test
        fun `Should return 405 for DELETE`() {
            val petId = createPet()

            Given {
                header(getAuthorizationBearer(VET_TEST_USER))
            } When {
                port(embeddedServer.port)
                delete("/api/pets/$petId/medical-records/${randomUUID()}")
            } Then {
                statusCode(HttpStatus.METHOD_NOT_ALLOWED.code)
            }
        }

    }

    @Nested
    inner class ImmutabilityAtDatabaseLayer {

        @Test
        fun `Direct SQL UPDATE on pet_medical_records should be rejected by the database trigger`() {
            val petId = createPet()
            val record = createMedicalRecord(petId, LocalDate.of(2024, 6, 15), PetMedicalRecordType.VACCINATION, "Original notes")

            val updatePublisher: Publisher<Long> = r2dbc.withTransaction { status ->
                Mono.from(
                    status.connection.createStatement(
                        "UPDATE pet_medical_records SET notes = 'Modified notes' WHERE id = '${record.id}'"
                    ).execute()
                ).flatMap { result ->
                    Mono.from(result.map { row -> row.get(0) as Long })
                }
            }

            assertThatCode { Mono.from(updatePublisher).block() }
                .isInstanceOf(Exception::class.java)
                .hasMessageContaining("immutable")
        }

    }

}
