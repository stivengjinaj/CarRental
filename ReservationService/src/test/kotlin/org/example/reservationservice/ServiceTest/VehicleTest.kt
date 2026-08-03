package org.example.reservationservice.ServiceTest

import org.example.reservationservice.IntegrationTest
import org.example.reservationservice.dtos.CreateVehicleDTO
import org.example.reservationservice.enums.VehicleStatus
import org.example.reservationservice.exceptions.CarModelNotFound
import org.example.reservationservice.exceptions.DuplicateVehicleException
import org.example.reservationservice.exceptions.VehicleNotFoundException
import org.example.reservationservice.services.NoteServiceImpl
import org.example.reservationservice.services.VehicleServiceImpl
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.test.annotation.Rollback
import org.springframework.transaction.annotation.Transactional
import kotlin.test.assertNotNull

class VehicleTest: IntegrationTest() {
    @Autowired
    private lateinit var vehicleServiceImpl: VehicleServiceImpl
    @Autowired
    private lateinit var noteServiceImpl: NoteServiceImpl
    val createVehicleDTO = CreateVehicleDTO(
        licensePlate = "AB123CD",
        vin = "1HGCM82633A004352",
        status = VehicleStatus.AVAILABLE,
        kilometers = 50000,
        needsCleaning = true,
        needsRepair = false,
        notes = "Revisione effettuata a marzo",
        modelId = 1L
    )
    @Nested
    @DisplayName("get vehicles test")
    open inner class GetVehicles {
        @Test
        @Transactional
        @Rollback
        open fun getAllPagination() {
            val vehicles = vehicleServiceImpl.getAll(0, 3, "id,asc", null, null, null, null, null, null)
            assert(vehicles.size == 3)
        }

        @Test
        @Transactional
        @Rollback
        open fun getAllCorrect() {
            val vehicles = vehicleServiceImpl.getAll(0, 10, "id,asc", null, null, null, null, null, null)
            assert(vehicles.content.size == 6)
        }

        @Test
        @Transactional
        @Rollback
        open fun filterKilometers() {
            val vehicles = vehicleServiceImpl.getAll(0, 3, "id,asc", null, null, null, 150000, 200000, null)
            assert(vehicles.content.size == 1)
        }

        @Test
        @Transactional
        @Rollback
        open fun filterNeedCleaning() {
            val vehicles = vehicleServiceImpl.getAll(0, 3, "id,asc", null, true, null, null, null, null)
            assert(vehicles.content.size == 2)
        }

        @Test
        @Transactional
        @Rollback
        open fun getOrdered() {
            val vehicles = vehicleServiceImpl.getAll(0, 3, "id,asc", null, null, null, null, null, null)
            assert(vehicles.content[0].id == 1L)
            assert(vehicles.content[1].id == 2L)
            assert(vehicles.content[2].id == 3L)
        }

        @Test
        @Transactional
        @Rollback
        open fun filterCarModel() {
            val vehicles = vehicleServiceImpl.getAll(0, 3, "id,asc", null, null, null, null, null, 1)
            assert(vehicles.content.size == 2)
        }
    }
    @Nested
    @DisplayName("createVehicle")
    open inner class CreateVehicle {
        @Test
        @Transactional
        @Rollback
        open fun createOk() {
            val vehicles = vehicleServiceImpl.create(createVehicleDTO)
            println(vehicles)
            assertNotNull(vehicles)
        }
        //dovrebbe lanciare questa eccezione
        @Test
        @Transactional
        @Rollback
        open fun noDuplicatedVehicle() {
            vehicleServiceImpl.create(createVehicleDTO)
            assertThrows<DuplicateVehicleException> {
                vehicleServiceImpl.create(createVehicleDTO)
            }
        }
        @Test
        @Transactional
        @Rollback
        open fun noCarModelFound() {
            val createVehicleDTO = CreateVehicleDTO(
                licensePlate = "AB123CD",
                vin = "1HGCM82633A004352",
                status = VehicleStatus.AVAILABLE,
                kilometers = 50000,
                needsCleaning = true,
                needsRepair = false,
                notes = "Revisione effettuata a marzo",
                modelId = 1000L
            )
            assertThrows<CarModelNotFound> {
                vehicleServiceImpl.create(createVehicleDTO)
            }
        }
        //vin duplication check is missing
        @Test
        @Transactional
        @Rollback
        open fun noDuplicatedVin() {
            val createVehicleDTO1 = CreateVehicleDTO(
                licensePlate = "AB123CD",
                vin = "1HGCM82633A004352",
                status = VehicleStatus.AVAILABLE,
                kilometers = 50000,
                needsCleaning = true,
                needsRepair = false,
                notes = "Revisione effettuata a marzo",
                modelId = 1L
            )
            vehicleServiceImpl.create(createVehicleDTO1)
            val createVehicleDTO2 = CreateVehicleDTO(
                licensePlate = "AAAAAAAAAA",
                vin = "1HGCM82633A004352",
                status = VehicleStatus.AVAILABLE,
                kilometers = 50000,
                needsCleaning = true,
                needsRepair = false,
                notes = "Revisione effettuata a marzo",
                modelId = 1L
            )
            assertThrows<Exception> {
                vehicleServiceImpl.create(createVehicleDTO)
            }
        }
    }
    @Nested
    @DisplayName("updateVehicle")
    open inner class UpdateVehicle {
        @Test
        @Transactional
        @Rollback
        open fun updateOk() {
            val vehicle = vehicleServiceImpl.update(1L, createVehicleDTO)
            assert(vehicle.kilometers == createVehicleDTO.kilometers)
            assert(vehicle.status == createVehicleDTO.status)
            assert(vehicle.needsRepair == createVehicleDTO.needsRepair)
            assert(vehicle.needsCleaning == createVehicleDTO.needsCleaning)
            assert(vehicle.notes == createVehicleDTO.notes)
        }
        @Test
        @Transactional
        @Rollback
        open fun vehicleNotFound() {
            assertThrows<VehicleNotFoundException> {
                vehicleServiceImpl.update(1000L, createVehicleDTO)
            }
        }
    }
    @Nested
    @DisplayName("deleteVehicle")
    open inner class DeleteVehicle {
        @Test
        @Transactional
        @Rollback
        open fun deleteOk() {
            val v = vehicleServiceImpl.getById(1L)
            assertNotNull(v)
            vehicleServiceImpl.delete(1L)
            assertThrows<VehicleNotFoundException> {
                vehicleServiceImpl.getById(1L)
            }

        }
        @Test
        @Transactional
        @Rollback
        open fun vehicleNotFound() {
            assertThrows<VehicleNotFoundException> {
                vehicleServiceImpl.delete(1000L)
            }
        }
    }
    //non è esplicitato che lanci l'eccezione
    @Test
    @Transactional
    @Rollback
    fun deleteVehicleAndNotes() {
        //should delete in cascade
        var notes = noteServiceImpl.getNotesForVehicle(1L,null,null,null,null,null, null)
        assert(notes.content.size == 2)
        vehicleServiceImpl.delete(1L)
        assertThrows<VehicleNotFoundException> { noteServiceImpl.getNotesForVehicle(1L,null,null,null,null,null, null) }
    }

}