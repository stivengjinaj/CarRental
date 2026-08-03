package org.example.reservationservice.ControllerTest

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import org.example.reservationservice.IntegrationTest
import org.example.reservationservice.dtos.*
import org.example.reservationservice.enums.VehicleStatus
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.*
import org.springframework.transaction.annotation.Transactional

@Transactional
@SpringBootTest
@AutoConfigureMockMvc
class MockVehicleIntegrationTest: IntegrationTest()
{
    @Autowired
    private lateinit var mockMvc: MockMvc
    val v = CreateVehicleDTO(
        licensePlate = "AB123CD22",
        vin = "1HGCM82633A004352",
        status = VehicleStatus.AVAILABLE,
        kilometers = 50000,
        needsCleaning = true,
        needsRepair = false,
        notes = "Revisione effettuata a marzo",
        modelId = 1L
    )

    @Test
    fun getAllWithoutParams() {
        mockMvc.get("/api/v1/vehicles/") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            content { jsonPath("$.content.length()") {
                value(6)
            } }
        }
    }
    @Test
    fun wrongPageParam() {
        mockMvc.get("/api/v1/vehicles/") {
            accept = MediaType.APPLICATION_JSON
            param("page","ciao")
        }.andExpect {
            status { isBadRequest() }
        }
    }

    @Test
    fun getById() {
        val id = 1L
        mockMvc.get("/api/v1/vehicles/$id/") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            content { jsonPath("$.licensePlate") { value("AA123BB") } }
        }
    }
    @Test
    fun getByIdNotFound() {
        val id = 999L
        mockMvc.get("/api/v1/vehicles/$id/") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isNotFound() }
        }
    }

    @Test
    fun createVehicleOk() {
        val json = jacksonObjectMapper().writeValueAsString(v)
        mockMvc.post("/api/v1/vehicles/") {
            accept = MediaType.APPLICATION_JSON
            contentType = MediaType.APPLICATION_JSON
            content = json
        }.andExpect {
            status { isCreated() }
            content { contentType(MediaType.APPLICATION_JSON) }
            content { jsonPath("$.licensePlate") { value(v.licensePlate) } }
            content { jsonPath("$.vin") { value(v.vin) } }
        }
    }
    //should get a 404 error if the car model doesn't exist
    @Test
    fun createVehicle404() {
        val v = CreateVehicleDTO(
            licensePlate = "AB123CD22",
            vin = "1HGCM82633A004352",
            status = VehicleStatus.AVAILABLE,
            kilometers = 50000,
            needsCleaning = true,
            needsRepair = false,
            notes = "Revisione effettuata a marzo",
            modelId = 999L
        )
        val json = jacksonObjectMapper().writeValueAsString(v)
        mockMvc.post("/api/v1/vehicles/") {
            accept = MediaType.APPLICATION_JSON
            contentType = MediaType.APPLICATION_JSON
            content = json
        }.andExpect {
            status { isNotFound() }
        }
    }
    //should get a 409 error if the vin or the licensePlate already exist
    @Test
    fun createVehicle409() {
        val v = CreateVehicleDTO(
            licensePlate = "AA123BB",
            vin = "1HGCM82633A004352",
            status = VehicleStatus.AVAILABLE,
            kilometers = 50000,
            needsCleaning = true,
            needsRepair = false,
            notes = "Revisione effettuata a marzo",
            modelId = 999L
        )
        val json = jacksonObjectMapper().writeValueAsString(v)
        mockMvc.post("/api/v1/vehicles/") {
            accept = MediaType.APPLICATION_JSON
            contentType = MediaType.APPLICATION_JSON
            content = json
        }.andExpect {
            status { isConflict() }
        }
    }

    @Test
    fun updateVehicleOk() {
        val id = 1L
        val v = CreateVehicleDTO(
            licensePlate = "AB123CD22",
            vin = "1HGCM82633A004352",
            status = VehicleStatus.AVAILABLE,
            kilometers = 50000,
            needsCleaning = true,
            needsRepair = false,
            notes = "Revisione effettuata a marzo",
            modelId = 1L
        )
        val json = jacksonObjectMapper().writeValueAsString(v)
        mockMvc.put("/api/v1/vehicles/$id/") {
            accept = MediaType.APPLICATION_JSON
            contentType = MediaType.APPLICATION_JSON
            content = json
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
        }
    }
    //should return a 404 error if the vehicleId does not exist
    @Test
    fun updateVehicle404() {
        val id = 999L
        val v = CreateVehicleDTO(
            licensePlate = "AB123CD22",
            vin = "1HGCM82633A004352",
            status = VehicleStatus.AVAILABLE,
            kilometers = 50000,
            needsCleaning = true,
            needsRepair = false,
            notes = "Revisione effettuata a marzo",
            modelId = 1L
        )
        val json = jacksonObjectMapper().writeValueAsString(v)
        mockMvc.put("/api/v1/vehicles/$id/") {
            accept = MediaType.APPLICATION_JSON
            contentType = MediaType.APPLICATION_JSON
            content = json
        }.andExpect {
            status { isNotFound() }
        }
    }

    @Test
    fun deleteVehicle() {
        val id = 1L
        mockMvc.delete("/api/v1/vehicles/$id/") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { 204 }
        }
    }
    //should return a 404 error if the vehicleId does not exist
    @Test
    fun deleteVehicle404() {
        val id = 999L
        mockMvc.delete("/api/v1/vehicles/$id/") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isNotFound() }
        }
    }

    @Nested
    @DisplayName("")
    open inner class IntegrationTest {
        //create a new car model + related vehicle + related note
        @Test
        open fun createCarModelVehiclesNote() {
            val carModel = CarModelDTO(
                id = 1L,
                brand = "Audi",
                model = "A3",
                modelYear = 2023,
                segment = "Compact",
                numDoors = 4,
                seatingCapacity = 5,
                luggageCapacity = 470,
                category = "Sedan",
                engineType = EngineType.PETROL,
                transmissionType = TransmissionType.AUTOMATIC,
                drivetrain = Drivetrain.FWD,
                motorDisplacement = 1800,
                airConditioning = true,
                infotainmentOptions = setOf("Bluetooth", "Apple CarPlay", "Android Auto"),
                safetyFeatures = listOf("ABS", "Airbags", "Lane Assist", "Collision Warning"),
                rentalPricePerDay = 45.99
            )

            val carModelJson = jacksonObjectMapper().writeValueAsString(carModel)

            mockMvc.post("/api/v1/models/") {
                accept = MediaType.APPLICATION_JSON
                contentType = MediaType.APPLICATION_JSON
                content = carModelJson
            }.andExpect {
                status { isCreated() }
                content { contentType(MediaType.APPLICATION_JSON) }
            }

            val vehicle = CreateVehicleDTO(
                licensePlate = "AB123CD22",
                vin = "1HGCM82633A004352",
                status = VehicleStatus.AVAILABLE,
                kilometers = 5000,
                needsCleaning = true,
                needsRepair = false,
                notes = "Revisione effettuata a marzo",
                modelId = 1L
            )

            val vehicleJson = jacksonObjectMapper().writeValueAsString(vehicle)

            val vehicleResult = mockMvc.post("/api/v1/vehicles/") {
                accept = MediaType.APPLICATION_JSON
                contentType = MediaType.APPLICATION_JSON
                content = vehicleJson
            }.andExpect {
                status { isCreated() }
                content { contentType(MediaType.APPLICATION_JSON) }
            }.andReturn()

            val responseJson = vehicleResult.response.contentAsString
            val vehicleId = jacksonObjectMapper().readTree(responseJson).get("id").asLong()

            val note = CreateNoteDTO(content = "this is a new note", author = "pippo")
            val noteJson = jacksonObjectMapper().writeValueAsString(note)

            mockMvc.post("/api/v1/vehicles/$vehicleId/notes/") {
                accept = MediaType.APPLICATION_JSON
                contentType = MediaType.APPLICATION_JSON
                content = noteJson
            }.andExpect {
                status { isCreated() }
                content { contentType(MediaType.APPLICATION_JSON) }
                content { jsonPath("$.author") { value("pippo") } }
                content { jsonPath("$.content") { value("this is a new note") } }
            }

            mockMvc.get("/api/v1/vehicles/$vehicleId/notes/") {
                accept = MediaType.APPLICATION_JSON
                param("author", "pippo")
            }.andExpect {
                status { isOk() }
                content { contentType(MediaType.APPLICATION_JSON) }
                content { jsonPath("$.content.length()") {
                    value(1)
                } }
            }
        }
        @Test
        open fun deleteCascadeCarModel() {
            val carModel = CarModelDTO(
                id = null,
                brand = "Audi",
                model = "A3",
                modelYear = 2023,
                segment = "Compact",
                numDoors = 4,
                seatingCapacity = 5,
                luggageCapacity = 470,
                category = "Sedan",
                engineType = EngineType.PETROL,
                transmissionType = TransmissionType.AUTOMATIC,
                drivetrain = Drivetrain.FWD,
                motorDisplacement = 1800,
                airConditioning = true,
                infotainmentOptions = setOf("Bluetooth", "Apple CarPlay", "Android Auto"),
                safetyFeatures = listOf("ABS", "Airbags", "Lane Assist", "Collision Warning"),
                rentalPricePerDay = 45.99
            )

            val modelJson = jacksonObjectMapper().writeValueAsString(carModel)
            val carModelResult = mockMvc.post("/api/v1/models/") {
                accept = MediaType.APPLICATION_JSON
                contentType = MediaType.APPLICATION_JSON
                content = modelJson
            }.andExpect {
                status { isCreated() }
            }.andReturn()

            val carModelId = jacksonObjectMapper()
                .readTree(carModelResult.response.contentAsString)
                .get("id").asLong()

            val vehicle = CreateVehicleDTO(
                licensePlate = "AB123CD22",
                vin = "1HGCM82633A004352",
                status = VehicleStatus.AVAILABLE,
                kilometers = 5000,
                needsCleaning = true,
                needsRepair = false,
                notes = "Revisione effettuata a marzo",
                modelId = carModelId
            )

            val vehicleJson = jacksonObjectMapper().writeValueAsString(vehicle)
            val vehicleResult = mockMvc.post("/api/v1/vehicles/") {
                accept = MediaType.APPLICATION_JSON
                contentType = MediaType.APPLICATION_JSON
                content = vehicleJson
            }.andExpect {
                status { isCreated() }
            }.andReturn()

            val vehicleId = jacksonObjectMapper()
                .readTree(vehicleResult.response.contentAsString)
                .get("id").asLong()

            val note = CreateNoteDTO("this is a new note", "pippo")
            val noteJson = jacksonObjectMapper().writeValueAsString(note)

            mockMvc.post("/api/v1/vehicles/$vehicleId/notes/") {
                accept = MediaType.APPLICATION_JSON
                contentType = MediaType.APPLICATION_JSON
                content = noteJson
            }.andExpect {
                status { isCreated() }
            }

            mockMvc.delete("/api/v1/models/$carModelId") {
                accept = MediaType.APPLICATION_JSON
            }.andExpect {
                status { isOk() }
            }
        }

        @Test
        open fun createMultipleNotes() {
            val carModel = CarModelDTO(
                id = null,
                brand = "Audi",
                model = "A3",
                modelYear = 2023,
                segment = "Compact",
                numDoors = 4,
                seatingCapacity = 5,
                luggageCapacity = 470,
                category = "Sedan",
                engineType = EngineType.PETROL,
                transmissionType = TransmissionType.AUTOMATIC,
                drivetrain = Drivetrain.FWD,
                motorDisplacement = 1800,
                airConditioning = true,
                infotainmentOptions = setOf("Bluetooth"),
                safetyFeatures = listOf("ABS"),
                rentalPricePerDay = 45.99
            )
            var json = jacksonObjectMapper().writeValueAsString(carModel)
            val carModelResult = mockMvc.post("/api/v1/models/") {
                accept = MediaType.APPLICATION_JSON
                contentType = MediaType.APPLICATION_JSON
                content = json
            }.andExpect {
                status { isCreated() }
            }.andReturn()
            val modelId = jacksonObjectMapper().readTree(carModelResult.response.contentAsString)["id"].asLong()

            val v = CreateVehicleDTO(
                licensePlate = "AB123CD22",
                vin = "1HGCM82633A004352",
                status = VehicleStatus.AVAILABLE,
                kilometers = 5000,
                needsCleaning = true,
                needsRepair = false,
                notes = "Revisione effettuata a marzo",
                modelId = modelId
            )
            json = jacksonObjectMapper().writeValueAsString(v)
            val vehicleResult = mockMvc.post("/api/v1/vehicles/") {
                accept = MediaType.APPLICATION_JSON
                contentType = MediaType.APPLICATION_JSON
                content = json
            }.andExpect {
                status { isCreated() }
            }.andReturn()
            val vehicleId = jacksonObjectMapper().readTree(vehicleResult.response.contentAsString)["id"].asLong()

            val note = CreateNoteDTO("this is a new note", "pippo")
            json = jacksonObjectMapper().writeValueAsString(note)
            repeat(3) {
                mockMvc.post("/api/v1/vehicles/$vehicleId/notes/") {
                    accept = MediaType.APPLICATION_JSON
                    contentType = MediaType.APPLICATION_JSON
                    content = json
                }.andExpect {
                    status { isCreated() }
                }
            }

            mockMvc.get("/api/v1/vehicles/$vehicleId/notes/") {
                accept = MediaType.APPLICATION_JSON
                param("author", "pippo")
            }.andExpect {
                status { isOk() }
                content { contentType(MediaType.APPLICATION_JSON) }
                content { jsonPath("$.content.length()") { value(3) } }
            }
        }

        @Test
        open fun updatingVehicle() {
            val carModel = CarModelDTO(
                id = null,
                brand = "Audi",
                model = "A3",
                modelYear = 2023,
                segment = "Compact",
                numDoors = 4,
                seatingCapacity = 5,
                luggageCapacity = 470,
                category = "Sedan",
                engineType = EngineType.PETROL,
                transmissionType = TransmissionType.AUTOMATIC,
                drivetrain = Drivetrain.FWD,
                motorDisplacement = 1800,
                airConditioning = true,
                infotainmentOptions = setOf("Bluetooth", "Apple CarPlay", "Android Auto"),
                safetyFeatures = listOf("ABS", "Airbags", "Lane Assist", "Collision Warning"),
                rentalPricePerDay = 45.99
            )
            var json = jacksonObjectMapper().writeValueAsString(carModel)
            val modelResult = mockMvc.post("/api/v1/models/") {
                accept = MediaType.APPLICATION_JSON
                contentType = MediaType.APPLICATION_JSON
                content = json
            }.andExpect {
                status { isCreated() }
            }.andReturn()
            val createdModelId = jacksonObjectMapper()
                .readTree(modelResult.response.contentAsString)["id"].asLong()

            val createVehicle = CreateVehicleDTO(
                licensePlate = "AB123CD22",
                vin = "1HGCM82633A004352",
                status = VehicleStatus.AVAILABLE,
                kilometers = 5000,
                needsCleaning = true,
                needsRepair = false,
                notes = "Revisione effettuata a marzo",
                modelId = createdModelId
            )
            json = jacksonObjectMapper().writeValueAsString(createVehicle)
            val vehicleResult = mockMvc.post("/api/v1/vehicles/") {
                accept = MediaType.APPLICATION_JSON
                contentType = MediaType.APPLICATION_JSON
                content = json
            }.andExpect {
                status { isCreated() }
            }.andReturn()
            val vehicleId = jacksonObjectMapper()
                .readTree(vehicleResult.response.contentAsString)["id"].asLong()

            val updatedVehicle = CreateVehicleDTO(
                licensePlate = "NEW123",
                vin = "NEWVINCODE123",
                status = VehicleStatus.RENTED,
                kilometers = 9999,
                needsCleaning = false,
                needsRepair = true,
                notes = "Updated note",
                modelId = createdModelId
            )
            json = jacksonObjectMapper().writeValueAsString(updatedVehicle)
            mockMvc.put("/api/v1/vehicles/$vehicleId/") {
                accept = MediaType.APPLICATION_JSON
                contentType = MediaType.APPLICATION_JSON
                content = json
            }.andExpect {
                status { isOk() }
                content { contentType(MediaType.APPLICATION_JSON) }
            }

            mockMvc.get("/api/v1/vehicles/$vehicleId/") {
                accept = MediaType.APPLICATION_JSON
            }.andExpect {
                status { isOk() }
                content { contentType(MediaType.APPLICATION_JSON) }
                content {
                    jsonPath("$.licensePlate") { value("AB123CD22") }
                    jsonPath("$.vin") { value("1HGCM82633A004352") }
                    jsonPath("$.status") { value("RENTED") }
                    jsonPath("$.kilometers") { value(9999) }
                    jsonPath("$.needsCleaning") { value(false) }
                    jsonPath("$.needsRepair") { value(true) }
                    jsonPath("$.notes") { value("Updated note") }
                    jsonPath("$.modelId") { value(createdModelId.toInt()) }
                }
            }
        }

    }
}
