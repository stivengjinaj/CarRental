package org.example.reservationservice.dtos

import java.time.LocalDate

data class MaintenanceRecordDTO(
    val id: Long? = null,
    val type: String,
    val date: LocalDate,
    val description: String?,
    val vehicleId: Long
)
