package org.example.reservationservice.ControllerTest

import com.fasterxml.jackson.databind.SerializationFeature
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import org.example.reservationservice.IntegrationTest
import org.example.reservationservice.dtos.CarModelDTO
import org.example.reservationservice.dtos.CreateVehicleDTO
import org.example.reservationservice.dtos.Drivetrain
import org.example.reservationservice.dtos.EngineType
import org.example.reservationservice.dtos.MaintenanceRecordDTO
import org.example.reservationservice.dtos.TransmissionType
import org.example.reservationservice.enums.VehicleStatus
import org.hamcrest.Matchers.*
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.*
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate
import java.util.*

@Transactional
@SpringBootTest
@AutoConfigureMockMvc
class MaintenanceControllerTest : IntegrationTest() {

    @Autowired
    private lateinit var mockMvc: MockMvc

    private val objectMapper = jacksonObjectMapper()

    private fun createVehicle(): Long {
        val carModelJson = objectMapper.writeValueAsString(
            CarModelDTO(
                id = null,
                brand = "TestBrand",
                model = "Model-${UUID.randomUUID()}",
                modelYear = 2024,
                segment = "Compact",
                numDoors = 4,
                seatingCapacity = 5,
                luggageCapacity = 300,
                category = "TestCategory",
                engineType = EngineType.ELECTRIC,
                transmissionType = TransmissionType.AUTOMATIC,
                drivetrain = Drivetrain.FWD,
                motorDisplacement = null,
                airConditioning = true,
                infotainmentOptions = setOf("Bluetooth"),
                safetyFeatures = listOf("Airbags"),
                rentalPricePerDay = 100.0
            )
        )

        val carModelResult = mockMvc.post("/api/v1/models/") {
            contentType = MediaType.APPLICATION_JSON
            content = carModelJson
        }.andReturn()

        val modelId = objectMapper.readTree(carModelResult.response.contentAsString).get("id")?.asLong()
            ?: throw IllegalStateException("Failed to create CarModel")

        val vehicleJson = objectMapper.writeValueAsString(
            CreateVehicleDTO(
                licensePlate = "TEST-${UUID.randomUUID()}",
                vin = "VIN-${UUID.randomUUID()}",
                status = VehicleStatus.AVAILABLE,
                kilometers = 1000,
                needsCleaning = false,
                needsRepair = false,
                notes = "Test vehicle",
                modelId = modelId
            )
        )

        val vehicleResult = mockMvc.post("/api/v1/vehicles/") {
            contentType = MediaType.APPLICATION_JSON
            content = vehicleJson
        }.andReturn()

        return objectMapper.readTree(vehicleResult.response.contentAsString).get("id")?.asLong()
            ?: throw IllegalStateException("Failed to create Vehicle")
    }

    private fun sampleMaintenance(vehicleId: Long) = MaintenanceRecordDTO(
        id = null,
        type = "Brake Inspection",
        date = LocalDate.now(),
        description = "Check brake pads",
        vehicleId = vehicleId
    )

    @Test
    fun createMaintenanceRecord() {
        val vehicleId = createVehicle()
        val dto = sampleMaintenance(vehicleId)
        val mapper = jacksonObjectMapper()
            .registerModule(JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)

        val json = mapper.writeValueAsString(dto)

        mockMvc.post("/api/v1/vehicles/$vehicleId/maintenances/") {
            contentType = MediaType.APPLICATION_JSON
            content = json
        }.andExpect {
            status { isCreated() }
            content { jsonPath("$.type", equalTo("Brake Inspection")) }
        }
    }

    @Test
    fun getMaintenanceRecords() {
        val vehicleId = 1L

        mockMvc.get("/api/v1/vehicles/$vehicleId/maintenances/") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isOk() }
            content { jsonPath("$.content.length()", greaterThanOrEqualTo(0)) }
        }
    }

    @Test
    fun updateMaintenanceRecord() {
        val objectMapper = jacksonObjectMapper()
            .registerModule(JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)

        val vehicleId = createVehicle()
        val createJson = objectMapper.writeValueAsString(sampleMaintenance(vehicleId))
        val createResponse = mockMvc.post("/api/v1/vehicles/$vehicleId/maintenances/") {
            contentType = MediaType.APPLICATION_JSON
            content = createJson
        }.andReturn()

        val id = objectMapper.readTree(createResponse.response.contentAsString).get("id").asLong()

        val updated = sampleMaintenance(vehicleId).copy(type = "Updated Type", description = "Updated Desc")
        val updatedJson = objectMapper.writeValueAsString(updated)

        mockMvc.put("/api/v1/vehicles/$vehicleId/maintenances/$id") {
            contentType = MediaType.APPLICATION_JSON
            content = updatedJson
        }.andExpect {
            status { isOk() }
            content { jsonPath("$.type", equalTo("Updated Type")) }
        }
    }


    @Test
    fun deleteMaintenanceRecord() {
        val objectMapper = jacksonObjectMapper()
            .registerModule(JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)

        val vehicleId = createVehicle()
        val dto = sampleMaintenance(vehicleId)
        val json = objectMapper.writeValueAsString(dto)

        val createResult = mockMvc.post("/api/v1/vehicles/$vehicleId/maintenances/") {
            contentType = MediaType.APPLICATION_JSON
            content = json
        }.andReturn()

        val id = objectMapper.readTree(createResult.response.contentAsString).get("id").asLong()

        mockMvc.delete("/api/v1/maintenances/$id") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isNoContent() }
        }
    }
}