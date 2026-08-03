package org.example.reservationservice.dtos

import org.example.reservationservice.enums.ReservationStatus
import java.time.LocalDate

data class ReservationDTO(
    val id: Long,
    val vehicle: VehicleDTO,
    val username: String,
    val startDate: LocalDate,
    val endDate: LocalDate,
    val status: ReservationStatus,
    val totalPrice: Double,
)
