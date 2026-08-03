package org.example.reservationservice.integration.dtos

data class PaymentRequestDTO(
    val reservationId: Long,
    val amount: Double,
)