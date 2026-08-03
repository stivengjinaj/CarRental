package org.example.reservationservice.ServiceTest

import org.example.reservationservice.IntegrationTest
import org.example.reservationservice.dtos.CarModelDTO
import org.example.reservationservice.dtos.CreateVehicleDTO
import org.example.reservationservice.dtos.Drivetrain
import org.example.reservationservice.dtos.EngineType
import org.example.reservationservice.dtos.MaintenanceRecordDTO
import org.example.reservationservice.dtos.TransmissionType
import org.example.reservationservice.enums.VehicleStatus
import org.example.reservationservice.services.CarModelServiceImpl
import org.example.reservationservice.services.MaintenanceRecordServiceImpl
import org.example.reservationservice.services.VehicleServiceImpl
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.domain.PageRequest
import org.springframework.test.annotation.Rollback
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate
import java.util.*

class MaintenanceServiceTest : IntegrationTest() {

    @Autowired
    private lateinit var maintenanceService: MaintenanceRecordServiceImpl

    @Autowired
    private lateinit var vehicleService: VehicleServiceImpl

    @Autowired
    private lateinit var carModelService: CarModelServiceImpl

    private fun createSampleCarModel(): Long {
        val model = CarModelDTO(
            id = null,
            brand = "TestBrand",
            model = "Model-${UUID.randomUUID()}",
            modelYear = 2023,
            segment = "Sedan",
            numDoors = 4,
            seatingCapacity = 5,
            luggageCapacity = 450,
            category = "Economy",
            engineType = EngineType.PETROL,
            transmissionType = TransmissionType.MANUAL,
            drivetrain = Drivetrain.FWD,
            motorDisplacement = 1600,
            airConditioning = true,
            infotainmentOptions = setOf("Radio"),
            safetyFeatures = listOf("ABS"),
            rentalPricePerDay = 50.0
        )
        return requireNotNull(carModelService.create(model).id)
    }

    private fun createVehicleIfNone(): Long {
        val existing = vehicleService.getAll(0, 1, "id,asc", null, null, null, null, null, null)
        return if (existing.content.isNotEmpty()) {
            requireNotNull(existing.content.first().id)
        } else {
            val modelId = createSampleCarModel()
            val dto = CreateVehicleDTO(
                licensePlate = "TEST${UUID.randomUUID().toString().take(6)}",
                vin = "VIN${UUID.randomUUID().toString().take(10)}",
                status = VehicleStatus.AVAILABLE,
                kilometers = 10000,
                needsCleaning = false,
                needsRepair = false,
                notes = "Created for maintenance test",
                modelId = modelId
            )
            requireNotNull(vehicleService.create(dto).id)
        }
    }

    private fun createSampleMaintenance(vehicleId: Long): MaintenanceRecordDTO {
        return MaintenanceRecordDTO(
            id = null,
            type = "Test Maintenance",
            date = LocalDate.now(),
            description = "Basic checkup",
            vehicleId = vehicleId
        )
    }

    @Test
    @Transactional
    @Rollback
    fun `create and retrieve maintenance`() {
        val vehicleId = createVehicleIfNone()
        val created = maintenanceService.addMaintenance(vehicleId, createSampleMaintenance(vehicleId))
        val retrieved = maintenanceService.getMaintenanceById(vehicleId, requireNotNull(created.id))
        assertEquals(created.type, retrieved.type)
    }

    @Test
    @Transactional
    @Rollback
    fun `update maintenance record`() {
        val vehicleId = createVehicleIfNone()
        val created = maintenanceService.addMaintenance(vehicleId, createSampleMaintenance(vehicleId))
        val updated = created.copy(type = "Updated Type")
        val result = maintenanceService.updateMaintenance(vehicleId, requireNotNull(created.id), updated)
        assertEquals("Updated Type", result.type)
    }

    @Test
    @Transactional
    @Rollback
    fun `get paginated maintenance list`() {
        val vehicleId = createVehicleIfNone()
        maintenanceService.addMaintenance(vehicleId, createSampleMaintenance(vehicleId))
        val page = maintenanceService.getMaintenanceByVehicleId(vehicleId, null, null, null, PageRequest.of(0, 10))
        assertTrue(page.content.isNotEmpty())
    }

    @Test
    @Transactional
    @Rollback
    fun `delete maintenance record`() {
        val vehicleId = createVehicleIfNone()
        val created = maintenanceService.addMaintenance(vehicleId, createSampleMaintenance(vehicleId))
        val maintenanceId = requireNotNull(created.id)
        maintenanceService.deleteMaintenance(maintenanceId)
        assertThrows<org.example.reservationservice.exceptions.NotFoundException> {
            maintenanceService.getMaintenanceById(vehicleId, maintenanceId)
        }
    }
}