package org.example.reservationservice.integration.dtos

import java.time.LocalDateTime

data class PaymentResponseDTO(
    val paypalPaymentId: String,
    val amount: Double,
    val status: String,
    val currency: String,
    val createdAt: LocalDateTime,
    val reservationId: Long?,
    val url: String
)

