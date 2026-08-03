package org.example.reservationservice.ControllerTest

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import org.example.reservationservice.IntegrationTest
import org.example.reservationservice.dtos.CarModelDTO
import org.example.reservationservice.dtos.Drivetrain
import org.example.reservationservice.dtos.EngineType
import org.example.reservationservice.dtos.TransmissionType
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.delete
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post
import org.springframework.test.web.servlet.put
import java.util.*

@SpringBootTest
@AutoConfigureMockMvc
class CarModelTest : IntegrationTest() {

    @Autowired
    private lateinit var mockMvc: MockMvc

    private val objectMapper = jacksonObjectMapper()

    private fun createSampleCarModelDTO(): CarModelDTO {
        val uniqueModel = "Model-${UUID.randomUUID()}"
        return CarModelDTO(
            id = null,
            brand = "Tesla",
            model = uniqueModel,
            modelYear = 2023,
            segment = "SUV",
            numDoors = 5,
            seatingCapacity = 7,
            luggageCapacity = 500,
            category = "Electric",
            engineType = EngineType.ELECTRIC,
            transmissionType = TransmissionType.AUTOMATIC,
            drivetrain = Drivetrain.AWD,
            motorDisplacement = null,
            airConditioning = true,
            infotainmentOptions = setOf("Bluetooth", "Navigation"),
            safetyFeatures = listOf("Airbags", "ABS"),
            rentalPricePerDay = 120.0
        )
    }

    @Test
    fun createCarModelOk() {
        val carModel = createSampleCarModelDTO()
        val json = objectMapper.writeValueAsString(carModel)

        mockMvc.post("/api/v1/models/") {
            contentType = MediaType.APPLICATION_JSON
            content = json
        }.andExpect {
            status { isCreated() }
            content { contentType(MediaType.APPLICATION_JSON) }
            content { jsonPath("$.brand") { value("Tesla") } }
            content { jsonPath("$.model") { value(carModel.model) } }
        }
    }

    @Test
    fun getCarModelByIdOk() {
        val carModel = createSampleCarModelDTO()
        val json = objectMapper.writeValueAsString(carModel)

        val result = mockMvc.post("/api/v1/models/") {
            contentType = MediaType.APPLICATION_JSON
            content = json
        }.andReturn()

        val createdJson = objectMapper.readTree(result.response.contentAsString)
        val createdId = createdJson.get("id")?.asLong() ?: throw IllegalStateException("ID not returned")

        mockMvc.get("/api/v1/models/$createdId/") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            content { jsonPath("$.id") { value(createdId.toInt()) } }
            content { jsonPath("$.brand") { value("Tesla") } }
        }
    }

    @Test
    fun updateCarModelOk() {
        val carModel = createSampleCarModelDTO()
        val json = objectMapper.writeValueAsString(carModel)

        val result = mockMvc.post("/api/v1/models/") {
            contentType = MediaType.APPLICATION_JSON
            content = json
        }.andReturn()

        val createdJson = objectMapper.readTree(result.response.contentAsString)
        val createdId = createdJson.get("id")?.asLong() ?: throw IllegalStateException("ID not returned")

        val updatedCarModel = carModel.copy(
            brand = "UpdatedBrand",
            model = "UpdatedModel",
            rentalPricePerDay = 150.0
        )
        val updatedJson = objectMapper.writeValueAsString(updatedCarModel)

        mockMvc.put("/api/v1/models/$createdId") {
            contentType = MediaType.APPLICATION_JSON
            content = updatedJson
        }.andExpect {
            status { isOk() }
            content { jsonPath("$.brand") { value("UpdatedBrand") } }
            content { jsonPath("$.model") { value("UpdatedModel") } }
        }
    }

    @Test
    fun deleteCarModelOk() {
        val carModel = createSampleCarModelDTO()
        val json = objectMapper.writeValueAsString(carModel)

        val result = mockMvc.post("/api/v1/models/") {
            contentType = MediaType.APPLICATION_JSON
            content = json
        }.andReturn()

        val createdJson = objectMapper.readTree(result.response.contentAsString)
        val createdId = createdJson.get("id")?.asLong() ?: throw IllegalStateException("ID not returned")

        mockMvc.delete("/api/v1/models/$createdId") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isOk() }
        }

        mockMvc.get("/api/v1/models/$createdId/") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isNotFound() }
        }
    }
}