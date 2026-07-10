package tech.aaregall.lab.petclinic.pet.infrastructure.adapters.input.http

import io.micronaut.http.HttpStatus
import io.micronaut.runtime.server.EmbeddedServer
import io.micronaut.test.extensions.junit5.annotation.MicronautTest
import io.micronaut.test.extensions.testresources.annotation.TestResourcesProperties
import io.restassured.http.ContentType.JSON
import io.restassured.module.kotlin.extensions.Given
import io.restassured.module.kotlin.extensions.Then
import io.restassured.module.kotlin.extensions.When
import org.hamcrest.CoreMatchers.containsString
import org.hamcrest.CoreMatchers.notNullValue
import org.hamcrest.Matchers.equalTo
import org.hamcrest.Matchers.hasSize
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import tech.aaregall.lab.petclinic.pet.application.ports.input.CreatePetCommand
import tech.aaregall.lab.petclinic.pet.application.ports.input.CreatePetInputPort
import tech.aaregall.lab.petclinic.pet.application.ports.input.LogPetWeightCommand
import tech.aaregall.lab.petclinic.pet.application.ports.input.LogPetWeightInputPort
import tech.aaregall.lab.petclinic.pet.domain.model.PetType
import tech.aaregall.lab.petclinic.testresources.flyway.CleanDatabase
import tech.aaregall.lab.petclinic.testresources.keycloak.KeycloakFixture.Companion.getAuthorizationBearer
import tech.aaregall.lab.petclinic.testresources.keycloak.KeycloakPropsProvider
import tech.aaregall.lab.petclinic.testresources.mockserver.MockServerPropsProvider
import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID.randomUUID

@MicronautTest(transactional = false)
@CleanDatabase
@TestResourcesProperties(providers = [MockServerPropsProvider::class, KeycloakPropsProvider::class])
internal class PetWeightControllerIT(private val embeddedServer: EmbeddedServer) {

    @Nested
    inner class LogWeight(
        private val createPetInputPort: CreatePetInputPort
    ) {

        @Test
        fun `Should return 401 Unauthorized when no Authorization header`() {
            Given {
                pathParam("id", randomUUID())
                contentType(JSON)
                body("""{"weight_kg": 4.5, "measured_on": "${LocalDate.now()}"}""")
            } When {
                port(embeddedServer.port)
                post("/api/pets/{id}/weights")
            } Then {
                statusCode(HttpStatus.UNAUTHORIZED.code)
                body("message", equalTo("Unauthorized"))
            }
        }

        @Test
        fun `Should return 404 Not Found when Pet does not exist`() {
            Given {
                pathParam("id", randomUUID())
                header(getAuthorizationBearer())
                contentType(JSON)
                body("""{"weight_kg": 4.5, "measured_on": "${LocalDate.now()}"}""")
            } When {
                port(embeddedServer.port)
                post("/api/pets/{id}/weights")
            } Then {
                statusCode(HttpStatus.NOT_FOUND.code)
            }
        }

        @Test
        fun `Should return 400 Bad Request when weight_kg is zero or negative`() {
            val pet = createPetInputPort.createPet(
                CreatePetCommand(PetType.CAT, "Garfield", LocalDate.now().minusYears(2), null)
            ).block()!!

            Given {
                pathParam("id", pet.id.toString())
                header(getAuthorizationBearer())
                contentType(JSON)
                body("""{"weight_kg": -1.0, "measured_on": "${LocalDate.now()}"}""")
            } When {
                port(embeddedServer.port)
                post("/api/pets/{id}/weights")
            } Then {
                statusCode(HttpStatus.BAD_REQUEST.code)
                body(
                    "message", equalTo("Bad Request"),
                    "_embedded.errors.size()", equalTo(1),
                    "_embedded.errors[0].message", containsString("weightInKg")
                )
            }
        }

        @Test
        fun `Should return 400 Bad Request when measured_on is a future date`() {
            val pet = createPetInputPort.createPet(
                CreatePetCommand(PetType.DOG, "Snoopy", LocalDate.now().minusYears(1), null)
            ).block()!!

            Given {
                pathParam("id", pet.id.toString())
                header(getAuthorizationBearer())
                contentType(JSON)
                body("""{"weight_kg": 5.0, "measured_on": "${LocalDate.now().plusDays(1)}"}""")
            } When {
                port(embeddedServer.port)
                post("/api/pets/{id}/weights")
            } Then {
                statusCode(HttpStatus.BAD_REQUEST.code)
                body(
                    "message", equalTo("Bad Request"),
                    "_embedded.errors.size()", equalTo(1),
                    "_embedded.errors[0].message", containsString("measuredOn")
                )
            }
        }

        @Test
        fun `Should return 201 Created with measurement when Pet exists and request is valid`() {
            val pet = createPetInputPort.createPet(
                CreatePetCommand(PetType.RABBIT, "Bugs", LocalDate.now().minusYears(3), null)
            ).block()!!

            Given {
                pathParam("id", pet.id.toString())
                header(getAuthorizationBearer())
                contentType(JSON)
                body("""{"weight_kg": 2.30, "measured_on": "2026-06-01"}""")
            } When {
                port(embeddedServer.port)
                post("/api/pets/{id}/weights")
            } Then {
                statusCode(HttpStatus.CREATED.code)
                body(
                    "id", notNullValue(),
                    "weight_kg", equalTo(2.30f),
                    "measured_on", equalTo("2026-06-01")
                )
            }
        }

    }

    @Nested
    inner class GetWeightHistory(
        private val createPetInputPort: CreatePetInputPort,
        private val logPetWeightInputPort: LogPetWeightInputPort
    ) {

        @Test
        fun `Should return 401 Unauthorized when no Authorization header`() {
            Given {
                pathParam("id", randomUUID())
            } When {
                port(embeddedServer.port)
                get("/api/pets/{id}/weights")
            } Then {
                statusCode(HttpStatus.UNAUTHORIZED.code)
                body("message", equalTo("Unauthorized"))
            }
        }

        @Test
        fun `Should return 404 Not Found when Pet does not exist`() {
            Given {
                pathParam("id", randomUUID())
                header(getAuthorizationBearer())
            } When {
                port(embeddedServer.port)
                get("/api/pets/{id}/weights")
            } Then {
                statusCode(HttpStatus.NOT_FOUND.code)
            }
        }

        @Test
        fun `Should return 200 OK with empty array when Pet exists but has no weight measurements`() {
            val pet = createPetInputPort.createPet(
                CreatePetCommand(PetType.BIRD, "Tweety", LocalDate.now().minusYears(2), null)
            ).block()!!

            Given {
                pathParam("id", pet.id.toString())
                header(getAuthorizationBearer())
            } When {
                port(embeddedServer.port)
                get("/api/pets/{id}/weights")
            } Then {
                statusCode(HttpStatus.OK.code)
                body("$", hasSize<Any>(0))
            }
        }

        @Test
        fun `Should return 200 OK with measurements ordered by measuredOn ascending when Pet has weight measurements`() {
            val pet = createPetInputPort.createPet(
                CreatePetCommand(PetType.CAT, "Silvester", LocalDate.now().minusYears(4), null)
            ).block()!!

            logPetWeightInputPort.logPetWeight(
                LogPetWeightCommand(pet.id, BigDecimal("4.80"), LocalDate.of(2026, 3, 10))
            ).block()
            logPetWeightInputPort.logPetWeight(
                LogPetWeightCommand(pet.id, BigDecimal("4.50"), LocalDate.of(2026, 1, 5))
            ).block()

            Given {
                pathParam("id", pet.id.toString())
                header(getAuthorizationBearer())
            } When {
                port(embeddedServer.port)
                get("/api/pets/{id}/weights")
            } Then {
                statusCode(HttpStatus.OK.code)
                body(
                    "$", hasSize<Any>(2),
                    "[0].measured_on", equalTo("2026-01-05"),
                    "[0].weight_kg", equalTo(4.50f),
                    "[1].measured_on", equalTo("2026-03-10"),
                    "[1].weight_kg", equalTo(4.80f)
                )
            }
        }

    }

}
