package org.example.paymentservice.dtos

import org.example.paymentservice.enums.PaymentStatus
import java.time.LocalDateTime

data class PaymentDTO(
    val id: Long?,
    val paypalPaymentId: String,
    val amount: Double,
    val status: PaymentStatus,
    val currency: String,
    val createdAt: LocalDateTime,
    val reservationId: Long
)
