package org.example.paymentservice.integration

data class PaymentRequest(
    val reservationId: Long,
    val amount: Double,
)

