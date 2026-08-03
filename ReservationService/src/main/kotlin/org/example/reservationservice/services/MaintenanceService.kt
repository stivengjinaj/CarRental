package org.example.reservationservice.services

import org.example.reservationservice.dtos.MaintenanceRecordDTO
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import java.time.LocalDate

interface MaintenanceRecordService {
    fun getMaintenanceByVehicleId(
        vehicleId: Long,
        type: String?,
        fromDate: LocalDate?,
        toDate: LocalDate?,
        pageable: Pageable
    ): Page<MaintenanceRecordDTO>    fun getMaintenanceById(vehicleId: Long, maintenanceId: Long): MaintenanceRecordDTO
    fun addMaintenance(vehicleId: Long, dto: MaintenanceRecordDTO): MaintenanceRecordDTO
    fun updateMaintenance(vehicleId: Long, maintenanceId: Long, dto: MaintenanceRecordDTO): MaintenanceRecordDTO
    fun deleteMaintenance(id: Long)
}
