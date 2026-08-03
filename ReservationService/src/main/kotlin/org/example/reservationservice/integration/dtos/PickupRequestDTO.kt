package org.example.reservationservice.integration.dtos

import jakarta.validation.constraints.Min

data class PickupRequestDTO(
    @field:Min(1)
    val vehicleId: Long
)