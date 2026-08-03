package org.example.reservationservice.integration.dtos

import java.time.LocalDate

data class CreateReservationRequestDTO(
    val vehicleId: Long,
    val startDate: LocalDate,
    val endDate: LocalDate,
)