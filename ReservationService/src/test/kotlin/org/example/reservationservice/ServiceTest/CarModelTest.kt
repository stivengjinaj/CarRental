package org.example.reservationservice.ServiceTest

import org.example.reservationservice.IntegrationTest
import org.example.reservationservice.dtos.CarModelDTO
import org.example.reservationservice.dtos.Drivetrain
import org.example.reservationservice.dtos.EngineType
import org.example.reservationservice.dtos.TransmissionType
import org.example.reservationservice.exceptions.CarModelNotFound
import org.example.reservationservice.exceptions.DuplicateCarModel
import org.example.reservationservice.services.CarModelServiceImpl
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.test.annotation.Rollback
import org.springframework.transaction.annotation.Transactional

class CarModelTest : IntegrationTest() {

    @Autowired
    private lateinit var carModelServiceImpl: CarModelServiceImpl

    private fun createTestCarModelDTO(): CarModelDTO {
        return CarModelDTO(
            id = 0L,
            brand = "Tesla",
            model = "Model 300",
            modelYear = 2023,
            segment = "Sedan",
            numDoors = 4,
            seatingCapacity = 5,
            luggageCapacity = 425,
            category = "Electric",
            engineType = EngineType.ELECTRIC,
            transmissionType = TransmissionType.AUTOMATIC,
            drivetrain = Drivetrain.RWD,
            motorDisplacement = null,
            airConditioning = true,
            infotainmentOptions = setOf("Bluetooth", "Touchscreen", "Navigation"),
            safetyFeatures = listOf("ABS", "Lane Assist", "Airbags"),
            rentalPricePerDay = 75.0
        )
    }

    @Test
    @Transactional
    @Rollback
    fun createCarModelOk() {
        val carModelDTO = createTestCarModelDTO()
        val createdModel = carModelServiceImpl.create(carModelDTO)
        assertNotNull(createdModel)
        println(createdModel)
    }

    @Test
    @Transactional
    @Rollback
    fun duplicateCarModelThrows() {
        val carModelDTO = createTestCarModelDTO()
        carModelServiceImpl.create(carModelDTO)

        assertThrows(DuplicateCarModel::class.java) {
            carModelServiceImpl.create(carModelDTO)
        }
    }

    @Test
    @Transactional
    @Rollback
    fun getByIdOk() {
        val carModelDTO = createTestCarModelDTO()
        val createdModel = carModelServiceImpl.create(carModelDTO)
        val foundModel = carModelServiceImpl.getById(createdModel.id!!)

        assertNotNull(foundModel)
        assertEquals(createdModel.id, foundModel.id)
    }

    @Test
    @Transactional
    @Rollback
    fun getByIdNotFound() {
        assertThrows(CarModelNotFound::class.java) {
            carModelServiceImpl.getById(9999L) // id non esistente
        }
    }

    @Test
    @Transactional
    @Rollback
    fun updateCarModelOk() {
        val carModelDTO = CarModelDTO(
            id = 0L,
            brand = "UpdatedBrand",
            model = "UpdatedModel",
            modelYear = 2023,
            segment = "Sedan",
            numDoors = 4,
            seatingCapacity = 5,
            luggageCapacity = 425,
            category = "Electric",
            engineType = EngineType.ELECTRIC,
            transmissionType = TransmissionType.AUTOMATIC,
            drivetrain = Drivetrain.RWD,
            motorDisplacement = null,
            airConditioning = true,
            infotainmentOptions = setOf("Bluetooth", "Touchscreen", "Navigation"),
            safetyFeatures = listOf("ABS", "Lane Assist", "Airbags"),
            rentalPricePerDay = 99.99
        )

        val updatedModel = carModelServiceImpl.update(carModelDTO, 1L)

        assertEquals("UpdatedBrand", updatedModel.brand)
        assertEquals("UpdatedModel", updatedModel.model)
        assertEquals(99.99, updatedModel.rentalPricePerDay)
    }

    @Test
    @Transactional
    @Rollback
    fun deleteCarModelOk() {
        val carModelDTO = createTestCarModelDTO()
        val createdModel = carModelServiceImpl.create(carModelDTO)

        carModelServiceImpl.delete(createdModel.id!!)

        assertThrows(CarModelNotFound::class.java) {
            carModelServiceImpl.getById(createdModel.id)
        }
    }

    @Test
    @Transactional
    @Rollback
    fun deleteCarModelNotFound() {
        assertThrows(CarModelNotFound::class.java) {
            carModelServiceImpl.delete(9999L) // id non esistente
        }
    }
}