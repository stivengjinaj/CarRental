package org.example.reservationservice.integration.dtos

import jakarta.validation.constraints.NotNull
import java.time.LocalDate

data class UpdateReservationRequestDTO(
    @field:NotNull(message = "Starting date is missing")
    val startDate: LocalDate?,
    @field:NotNull(message = "End date is missing")
    val endDate: LocalDate?
)