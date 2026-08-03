package org.example.reservationservice.services

import org.example.reservationservice.dtos.MaintenanceRecordDTO
import org.example.reservationservice.entities.MaintenanceRecord
import org.example.reservationservice.exceptions.NotFoundException
import org.example.reservationservice.repositories.MaintenanceRecordRepository
import org.example.reservationservice.repositories.VehicleRepository
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.slf4j.LoggerFactory
import java.time.LocalDate


@Service
class MaintenanceRecordServiceImpl(
    private val maintenanceRepo: MaintenanceRecordRepository,
    private val vehicleRepo: VehicleRepository
): MaintenanceRecordService {

    private val logger = LoggerFactory.getLogger(MaintenanceRecordServiceImpl::class.java)

    override fun getMaintenanceByVehicleId(
        vehicleId: Long,
        type: String?,
        fromDate: LocalDate?,
        toDate: LocalDate?,
        pageable: Pageable
    ): Page<MaintenanceRecordDTO> {
        logger.info("Fetching maintenances for vehicleId=$vehicleId with filters=type=$type, fromDate=$fromDate, toDate=$toDate and paging=$pageable")

        val spec = MaintenanceSpecifications.withFilters(vehicleId, type, fromDate, toDate)

        val page = maintenanceRepo.findAll(spec, pageable)
        logger.debug("Found ${page.totalElements} records for vehicleId=$vehicleId")

        if (page.isEmpty) {
            throw NotFoundException("No maintenance records found for vehicleId $vehicleId")
        } else {
            logger.info("Found ${page.totalElements} maintenance records for vehicleId=$vehicleId")
        }

        return page.map { it.toDTO() }
    }

    override fun getMaintenanceById(vehicleId: Long, maintenanceId: Long): MaintenanceRecordDTO {
        val record = maintenanceRepo.findById(maintenanceId).orElseThrow {
            NotFoundException("Maintenance record with id $maintenanceId not found")
        }

        if (record.vehicle.id != vehicleId) {
            throw NotFoundException("Maintenance record with id $maintenanceId not found")
        }

        return record.toDTO()
    }


    override fun addMaintenance(vehicleId: Long, dto: MaintenanceRecordDTO): MaintenanceRecordDTO {
        val vehicle = vehicleRepo.findById(vehicleId).orElseThrow {
            NotFoundException("Vehicle with id $vehicleId not found")
        }

        val record = MaintenanceRecord(
            type = dto.type,
            date = dto.date,
            description = dto.description,
            vehicle = vehicle
        )

        return maintenanceRepo.save(record).toDTO()
    }

    override fun updateMaintenance(vehicleId: Long, maintenanceId: Long, dto: MaintenanceRecordDTO): MaintenanceRecordDTO {
        val vehicle = vehicleRepo.findById(vehicleId).orElseThrow {
            NotFoundException("Vehicle with id $vehicleId not found")
        }

        val record = maintenanceRepo.findById(maintenanceId).orElseThrow {
            NotFoundException("Maintenance record with id $maintenanceId not found")
        }

        if (record.vehicle.id != vehicle.id) {
            throw NotFoundException("Maintenance record with id $maintenanceId not found")
        }

        record.type = dto.type
        record.date = dto.date
        record.description = dto.description

        return maintenanceRepo.save(record).toDTO()
    }

    private fun MaintenanceRecord.toDTO(): MaintenanceRecordDTO {
        return MaintenanceRecordDTO(
            id = id,
            type = type,
            date = date,
            description = description,
            vehicleId = vehicle.id!!
        )
    }

    override fun deleteMaintenance(id: Long) {
        val record = maintenanceRepo.findById(id).orElseThrow {
            NotFoundException("Maintenance record with id $id not found")
        }
        maintenanceRepo.delete(record)
    }
}
